import { CommonModule } from '@angular/common';
import { AfterViewInit, ChangeDetectorRef, Component, ElementRef, OnDestroy, OnInit, ViewChild, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Book, BookDetails, DiscoveredBook, ReadingStatus } from './catalog/book.model';
import { BookService } from './catalog/book.service';
import { AuthService, AuthenticatedUser, Credentials } from './auth/auth.service';
import { ReadingNote } from './journal/reading-note.model';
import { ReadingNoteService } from './journal/reading-note.service';

@Component({
  imports: [CommonModule, ReactiveFormsModule],
  selector: 'app-root',
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App implements OnInit, AfterViewInit, OnDestroy {
  private readonly bookService = inject(BookService);
  private readonly authService = inject(AuthService);
  private readonly readingNoteService = inject(ReadingNoteService);
  private readonly changeDetector = inject(ChangeDetectorRef);
  private navigationObserver?: IntersectionObserver;
  @ViewChild('authDialog') private authDialog!: ElementRef<HTMLDialogElement>;
  @ViewChild('bookDialog') private bookDialog!: ElementRef<HTMLDialogElement>;
  @ViewChild('discoveryRail') private discoveryRail?: ElementRef<HTMLElement>;

  protected books: Book[] = [];
  protected savedBooks: Book[] = [];
  protected isLoading = true;
  protected isShelfLoading = false;
  protected shelfError = '';
  protected savingBookId: string | null = null;
  protected isSubmitting = false;
  protected errorMessage = '';
  protected catalogueError = '';
  protected searchQuery = '';
  protected currentUser: AuthenticatedUser | null = null;
  protected authMode: 'login' | 'register' = 'login';
  protected authError = '';
  protected isAuthSubmitting = false;
  protected isSigningOut = false;
  protected notes: ReadingNote[] = [];
  protected isNotesLoading = false;
  protected isNoteSubmitting = false;
  protected journalError = '';
  protected discoveryBooks: DiscoveredBook[] = [];
  protected discoveryQuery = '';
  protected isDiscoveryLoading = false;
  protected discoveryError = '';
  protected importingWorkKey: string | null = null;
  protected selectedBook: BookDetails | null = null;
  protected selectedLocalBook: Book | null = null;
  protected isDetailsLoading = false;
  protected detailsError = '';
  protected isStatusUpdating = false;
  protected activeSection = 'home';
  protected readonly featuredBook: DiscoveredBook = {
    workKey: 'OL59800W', title: 'The Left Hand of Darkness',
    author: 'Ursula K. Le Guin', coverId: 10618463, firstPublishYear: 1969,
  };
  protected readonly currentYear = new Date().getFullYear();

  protected readonly authForm = new FormGroup({
    email: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.email, Validators.maxLength(320)] }),
    password: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.minLength(12), Validators.maxLength(72)] }),
  });

  protected get filteredBooks(): Book[] {
    const query = this.searchQuery.trim().toLocaleLowerCase();
    if (!query) return this.books;
    return this.books.filter((book) =>
      `${book.title} ${book.author}`.toLocaleLowerCase().includes(query),
    );
  }

  protected isSaved(bookId: string): boolean {
    return this.savedBooks.some((book) => book.id === bookId);
  }

  protected isDiscoverySaved(workKey: string): boolean {
    return this.savedBooks.some((book) => book.openLibraryKey === workKey);
  }

  protected get selectedShelfBook(): Book | undefined {
    if (this.selectedLocalBook) {
      return this.savedBooks.find((book) => book.id === this.selectedLocalBook?.id);
    }
    return this.selectedBook
      ? this.savedBooks.find((book) => book.openLibraryKey === this.selectedBook?.workKey)
      : undefined;
  }

  protected get selectedBookNotes(): ReadingNote[] {
    const bookId = this.selectedShelfBook?.id;
    return bookId ? this.notes.filter((note) => note.bookId === bookId) : [];
  }

  protected coverUrl(coverId: number, size: 'M' | 'L' = 'M'): string {
    return `https://covers.openlibrary.org/b/id/${coverId}-${size}.jpg`;
  }

  protected initials(title: string): string {
    return title.split(/\s+/).slice(0, 2).map((word) => word[0]).join('').toLocaleUpperCase();
  }

  protected scrollDiscovery(direction: -1 | 1): void {
    const rail = this.discoveryRail?.nativeElement;
    if (!rail) return;
    const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    rail.scrollBy({
      behavior: reducedMotion ? 'auto' : 'smooth',
      left: direction * rail.clientWidth * 0.78,
    });
  }

  protected readonly bookForm = new FormGroup({
    title: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(255)] }),
    author: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(255)] }),
  });

  protected readonly noteForm = new FormGroup({
    bookId: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    content: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(2000)] }),
  });

  ngOnInit(): void {
    this.loadBooks();
    this.searchDiscovery();
    this.authService.currentUser().subscribe({
      next: (user) => { this.currentUser = user; this.changeDetector.markForCheck(); this.loadSavedBooks(); this.loadNotes(); },
      error: () => { this.currentUser = null; this.changeDetector.markForCheck(); },
    });
  }

  ngAfterViewInit(): void {
    if (typeof IntersectionObserver === 'undefined') return;

    const navigationSections = ['home', 'discover', 'shelf', 'classics', 'journal']
      .map((id) => document.getElementById(id))
      .filter((section): section is HTMLElement => section !== null);
    this.navigationObserver = new IntersectionObserver((entries) => {
      const visible = entries.filter((entry) => entry.isIntersecting)
        .sort((first, second) => second.intersectionRatio - first.intersectionRatio)[0];
      if (visible?.target.id) {
        this.activeSection = visible.target.id;
        this.changeDetector.markForCheck();
      }
    }, { rootMargin: '-20% 0px -62% 0px', threshold: [0, 0.2, 0.5] });
    navigationSections.forEach((section) => this.navigationObserver?.observe(section));
  }

  ngOnDestroy(): void {
    this.navigationObserver?.disconnect();
  }

  protected searchDiscovery(query?: string): void {
    if (this.isDiscoveryLoading) return;
    if (query !== undefined) this.discoveryQuery = query;
    const searchTerm = this.discoveryQuery.trim() || 'subject:fiction';
    if (searchTerm.length < 2 || searchTerm.length > 80) {
      this.discoveryError = 'Search with 2 to 80 characters.';
      return;
    }
    this.isDiscoveryLoading = true;
    this.discoveryError = '';
    this.bookService.discoverBooks(searchTerm).subscribe({
      next: (books) => {
        this.discoveryBooks = books;
        this.isDiscoveryLoading = false;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.discoveryError = 'Real books could not load. Check your connection and try again.';
        this.isDiscoveryLoading = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  protected importDiscoveredBook(book: DiscoveredBook): void {
    if (!this.currentUser) {
      this.openAuthDialog('login');
      return;
    }
    if (this.isDiscoverySaved(book.workKey) || this.importingWorkKey) return;
    this.importingWorkKey = book.workKey;
    this.discoveryError = '';
    this.bookService.importBook(book.workKey).subscribe({
      next: (imported) => {
        if (!this.books.some((existing) => existing.id === imported.id)) {
          this.books = [...this.books, imported].sort((first, second) => first.title.localeCompare(second.title));
        }
        if (!this.savedBooks.some((existing) => existing.id === imported.id)) {
          this.savedBooks = [imported, ...this.savedBooks];
        }
        this.importingWorkKey = null;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.discoveryError = 'Could not save that book. Try again.';
        this.importingWorkKey = null;
        this.changeDetector.markForCheck();
      },
    });
  }

  protected openBookDetails(book: DiscoveredBook | Book): void {
    const workKey = 'workKey' in book ? book.workKey : book.openLibraryKey;
    this.selectedLocalBook = 'id' in book ? book : null;
    if (!this.bookDialog.nativeElement.open) this.bookDialog.nativeElement.showModal();
    this.detailsError = '';
    if (!workKey) {
      this.isDetailsLoading = false;
      this.selectedBook = {
        workKey: '', title: book.title, author: book.author, coverId: book.coverId ?? 0,
        firstPublishYear: book.firstPublishYear, description: null, subjects: [],
      };
      return;
    }
    this.selectedBook = null;
    this.isDetailsLoading = true;
    this.bookService.getBookDetails(workKey).subscribe({
      next: (details) => {
        this.selectedBook = details;
        this.isDetailsLoading = false;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.detailsError = 'Book details could not load. Try again.';
        this.isDetailsLoading = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  protected closeBookDetails(): void {
    this.bookDialog.nativeElement.close();
    this.selectedBook = null;
    this.selectedLocalBook = null;
    this.isDetailsLoading = false;
    this.detailsError = '';
  }

  protected saveSelectedBook(): void {
    if (!this.selectedBook) return;
    if (this.selectedLocalBook) {
      this.saveBook(this.selectedLocalBook);
    } else if (this.selectedBook.workKey) {
      this.importDiscoveredBook(this.selectedBook);
    }
  }

  protected updateReadingStatus(readingStatus: ReadingStatus): void {
    const shelfBook = this.selectedShelfBook;
    if (!shelfBook || this.isStatusUpdating) return;
    this.isStatusUpdating = true;
    this.detailsError = '';
    this.bookService.updateReadingStatus(shelfBook.id, readingStatus).subscribe({
      next: (updated) => {
        this.savedBooks = this.savedBooks.map((book) => book.id === updated.id ? updated : book);
        this.isStatusUpdating = false;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.detailsError = 'Reading status could not be updated.';
        this.isStatusUpdating = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  protected openAuthDialog(mode: 'login' | 'register' = 'login'): void {
    this.authMode = mode;
    this.authError = '';
    this.authForm.reset();
    if (!this.authDialog.nativeElement.open) this.authDialog.nativeElement.showModal();
  }

  protected closeAuthDialog(): void {
    this.authDialog.nativeElement.close();
  }

  protected submitAuth(): void {
    this.authForm.markAllAsTouched();
    if (this.authForm.invalid) return;

    const credentials = this.authForm.getRawValue() as Credentials;
    this.authError = '';
    this.isAuthSubmitting = true;
    const request = this.authMode === 'register'
      ? this.authService.register(credentials)
      : this.authService.login(credentials);
    request.subscribe({
      next: (user) => {
        this.currentUser = user;
        this.isAuthSubmitting = false;
        this.closeAuthDialog();
        this.loadSavedBooks();
        this.loadNotes();
        this.changeDetector.markForCheck();
      },
      error: (error: { status?: number }) => {
        this.authError = this.authMode === 'register'
          ? (error.status === 409 ? 'That email already has an account. Sign in instead.' : 'We could not create your account. Check the details and try again.')
          : 'We could not sign you in with those details.';
        this.isAuthSubmitting = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  protected signOut(): void {
    this.isSigningOut = true;
    this.authService.logout().subscribe({
      next: () => { this.currentUser = null; this.savedBooks = []; this.notes = []; this.noteForm.reset(); this.isSigningOut = false; this.changeDetector.markForCheck(); },
      error: () => { this.authError = 'We could not sign you out. Try again.'; this.isSigningOut = false; this.changeDetector.markForCheck(); },
    });
  }

  protected addBook(): void {
    if (!this.currentUser) {
      this.openAuthDialog('login');
      return;
    }
    this.bookForm.markAllAsTouched();

    if (this.bookForm.invalid) {
      return;
    }

    this.isSubmitting = true;
    this.errorMessage = '';

    this.bookService.createBook(this.bookForm.getRawValue()).subscribe({
      next: (book) => {
        this.books = [...this.books, book].sort((first, second) => first.title.localeCompare(second.title));
        this.savedBooks = [book, ...this.savedBooks];
        this.bookForm.reset();
        this.isSubmitting = false;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.errorMessage = 'The book could not be added. Check that the API is running, then try again.';
        this.isSubmitting = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  protected saveBook(book: Book): void {
    if (!this.currentUser) {
      this.openAuthDialog('login');
      return;
    }
    if (this.isSaved(book.id) || this.savingBookId) return;
    this.savingBookId = book.id;
    this.shelfError = '';
    this.bookService.saveToMyShelf(book.id).subscribe({
      next: (saved) => { this.savedBooks = [saved, ...this.savedBooks]; this.savingBookId = null; this.changeDetector.markForCheck(); },
      error: () => { this.shelfError = 'Could not save that book. Try again.'; this.savingBookId = null; this.changeDetector.markForCheck(); },
    });
  }

  protected removeSavedBook(bookId: string): void {
    if (this.savingBookId) return;
    this.savingBookId = bookId;
    this.shelfError = '';
    this.bookService.removeFromMyShelf(bookId).subscribe({
      next: () => { this.savedBooks = this.savedBooks.filter((book) => book.id !== bookId); if (this.noteForm.controls.bookId.value === bookId) this.noteForm.controls.bookId.reset(); this.savingBookId = null; this.changeDetector.markForCheck(); },
      error: () => { this.shelfError = 'Could not remove that book. Try again.'; this.savingBookId = null; this.changeDetector.markForCheck(); },
    });
  }

  private loadSavedBooks(): void {
    const email = this.currentUser?.email;
    this.isShelfLoading = true;
    this.shelfError = '';
    this.bookService.getMyBooks().subscribe({
      next: (books) => { if (this.currentUser?.email !== email) return; this.savedBooks = books; this.isShelfLoading = false; this.changeDetector.markForCheck(); },
      error: () => { if (this.currentUser?.email !== email) return; this.shelfError = 'Your shelf could not load. Refresh to try again.'; this.isShelfLoading = false; this.changeDetector.markForCheck(); },
    });
  }

  protected addNote(): void {
    this.noteForm.markAllAsTouched();
    if (!this.noteForm.controls.content.value.trim()) {
      this.noteForm.controls.content.setErrors({ required: true });
    }
    if (this.noteForm.invalid || !this.currentUser) return;

    this.isNoteSubmitting = true;
    this.journalError = '';
    const request = this.noteForm.getRawValue();
    this.readingNoteService.createNote({ ...request, content: request.content.trim() }).subscribe({
      next: (note) => {
        this.notes = [note, ...this.notes];
        this.noteForm.reset();
        this.isNoteSubmitting = false;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.journalError = 'Your note could not be saved. Check that the book is still on your shelf and try again.';
        this.isNoteSubmitting = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  private loadNotes(): void {
    const email = this.currentUser?.email;
    this.isNotesLoading = true;
    this.journalError = '';
    this.readingNoteService.getNotes().subscribe({
      next: (notes) => { if (this.currentUser?.email !== email) return; this.notes = notes; this.isNotesLoading = false; this.changeDetector.markForCheck(); },
      error: () => { if (this.currentUser?.email !== email) return; this.journalError = 'Your journal could not load. Refresh to try again.'; this.isNotesLoading = false; this.changeDetector.markForCheck(); },
    });
  }

  private loadBooks(): void {
    this.bookService.getBooks().subscribe({
      next: (books) => {
        this.books = books;
        this.isLoading = false;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.catalogueError = 'Your shelf could not connect to the catalogue. Start the API and refresh to see your saved books.';
        this.isLoading = false;
        this.changeDetector.markForCheck();
      },
    });
  }
}

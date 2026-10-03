import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { App } from './app';

describe('App', () => {
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    HTMLDialogElement.prototype.showModal = function () { this.setAttribute('open', ''); };
    HTMLDialogElement.prototype.close = function () { this.removeAttribute('open'); };
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('loads the catalogue when created', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const request = httpTesting.expectOne('/api/books');
    expect(request.request.method).toBe('GET');
    request.flush([]);
    const discoveryRequest = httpTesting.expectOne((req) => req.url === '/api/discovery/books' && req.params.get('q') === 'subject:fiction');
    expect(discoveryRequest.request.method).toBe('GET');
    discoveryRequest.flush([{ workKey: 'OL20893680W', title: 'Piranesi', author: 'Susanna Clarke', coverId: 10226290, firstPublishYear: 2020 }]);
    const sessionRequest = httpTesting.expectOne('/api/auth/me');
    expect(sessionRequest.request.method).toBe('GET');
    sessionRequest.flush({ status: 401 }, { status: 401, statusText: 'Unauthorized' });
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('loads a signed-in reader’s shelf separately from the catalogue', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    httpTesting.expectOne('/api/books').flush([]);
    httpTesting.expectOne((req) => req.url === '/api/discovery/books' && req.params.get('q') === 'subject:fiction').flush([]);
    httpTesting.expectOne('/api/auth/me').flush({ id: 'reader-1', email: 'reader@example.com', createdAt: '2026-09-30T00:00:00Z' });
    const shelfRequest = httpTesting.expectOne('/api/me/books');
    expect(shelfRequest.request.method).toBe('GET');
    shelfRequest.flush([{ id: 'book-1', title: 'Piranesi', author: 'Susanna Clarke', createdAt: '2026-09-30T00:00:00Z', openLibraryKey: null, coverId: null, firstPublishYear: null }]);
    const notesRequest = httpTesting.expectOne('/api/me/notes');
    expect(notesRequest.request.method).toBe('GET');
    notesRequest.flush([{ id: 'note-1', bookId: 'book-1', bookTitle: 'Piranesi', bookAuthor: 'Susanna Clarke', content: 'A beautiful place.', createdAt: '2026-09-30T00:00:00Z' }]);
    await fixture.whenStable();
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Piranesi');
    expect(fixture.nativeElement.textContent).toContain('Remove from shelf');
    expect(fixture.nativeElement.textContent).toContain('A beautiful place.');
  });

  it('imports a real discovered book into the signed-in shelf', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    httpTesting.expectOne('/api/books').flush([]);
    httpTesting.expectOne((req) => req.url === '/api/discovery/books').flush([
      { workKey: 'OL20893680W', title: 'Piranesi', author: 'Susanna Clarke', coverId: 10226290, firstPublishYear: 2020 },
    ]);
    httpTesting.expectOne('/api/auth/me').flush({ id: 'reader-1', email: 'reader@example.com', createdAt: '2026-09-30T00:00:00Z' });
    httpTesting.expectOne('/api/me/books').flush([]);
    httpTesting.expectOne('/api/me/notes').flush([]);
    await fixture.whenStable();
    fixture.detectChanges();

    const saveButton = [...fixture.nativeElement.querySelectorAll('.recommendation .shelf-action')]
      .find((button: HTMLButtonElement) => button.textContent?.includes('Add to shelf')) as HTMLButtonElement;
    saveButton.click();
    const importRequest = httpTesting.expectOne('/api/me/books/import');
    expect(importRequest.request.method).toBe('POST');
    expect(importRequest.request.body).toEqual({ workKey: 'OL20893680W' });
    importRequest.flush({ id: 'book-1', title: 'Piranesi', author: 'Susanna Clarke', createdAt: '2026-09-30T00:00:00Z', openLibraryKey: 'OL20893680W', coverId: 10226290, firstPublishYear: 2020 });
    await fixture.whenStable();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('#shelf').textContent).toContain('Piranesi');
    expect(saveButton.textContent).toContain('On my shelf');
  });

  it('opens a real book detail view with description and subjects', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    httpTesting.expectOne('/api/books').flush([]);
    httpTesting.expectOne((req) => req.url === '/api/discovery/books').flush([
      { workKey: 'OL20893680W', title: 'Piranesi', author: 'Susanna Clarke', coverId: 10226290, firstPublishYear: 2020 },
    ]);
    httpTesting.expectOne('/api/auth/me').flush({ status: 401 }, { status: 401, statusText: 'Unauthorized' });
    await fixture.whenStable();
    fixture.detectChanges();

    (fixture.nativeElement.querySelector('.recommendation .cover-button') as HTMLButtonElement).click();
    const detailsRequest = httpTesting.expectOne('/api/discovery/books/OL20893680W');
    expect(detailsRequest.request.method).toBe('GET');
    detailsRequest.flush({
      workKey: 'OL20893680W', title: 'Piranesi', author: 'Susanna Clarke', coverId: 10226290,
      firstPublishYear: 2020, description: 'A house of endless rooms.', subjects: ['Fantasy', 'Labyrinths'],
    });
    await fixture.whenStable();
    fixture.detectChanges();

    const dialogText = fixture.nativeElement.querySelector('.book-dialog').textContent;
    expect(dialogText).toContain('A house of endless rooms.');
    expect(dialogText).toContain('Labyrinths');
  });
});

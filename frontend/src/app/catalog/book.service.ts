import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Book, BookDetails, CreateBookRequest, DiscoveredBook, ReadingStatus } from './book.model';

@Injectable({ providedIn: 'root' })
export class BookService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/books';

  getBooks(): Observable<Book[]> {
    return this.http.get<Book[]>(this.apiUrl);
  }

  discoverBooks(query: string): Observable<DiscoveredBook[]> {
    return this.http.get<DiscoveredBook[]>('/api/discovery/books', { params: { q: query } });
  }

  getBookDetails(workKey: string): Observable<BookDetails> {
    return this.http.get<BookDetails>(`/api/discovery/books/${workKey}`);
  }

  importBook(workKey: string): Observable<Book> {
    return this.http.post<Book>('/api/me/books/import', { workKey });
  }

  createBook(request: CreateBookRequest): Observable<Book> {
    return this.http.post<Book>(this.apiUrl, request);
  }

  getMyBooks(): Observable<Book[]> {
    return this.http.get<Book[]>('/api/me/books');
  }

  saveToMyShelf(bookId: string): Observable<Book> {
    return this.http.post<Book>(`/api/me/books/${bookId}`, {});
  }

  removeFromMyShelf(bookId: string): Observable<void> {
    return this.http.delete<void>(`/api/me/books/${bookId}`);
  }

  updateReadingStatus(bookId: string, readingStatus: ReadingStatus): Observable<Book> {
    return this.http.patch<Book>(`/api/me/books/${bookId}/status`, { readingStatus });
  }
}

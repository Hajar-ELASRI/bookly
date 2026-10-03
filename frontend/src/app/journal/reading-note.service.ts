import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { CreateReadingNoteRequest, ReadingNote } from './reading-note.model';

@Injectable({ providedIn: 'root' })
export class ReadingNoteService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/me/notes';

  getNotes(): Observable<ReadingNote[]> {
    return this.http.get<ReadingNote[]>(this.apiUrl);
  }

  createNote(request: CreateReadingNoteRequest): Observable<ReadingNote> {
    return this.http.post<ReadingNote>(this.apiUrl, request);
  }
}

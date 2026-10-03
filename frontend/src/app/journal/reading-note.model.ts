export interface ReadingNote {
  id: string;
  bookId: string;
  bookTitle: string;
  bookAuthor: string;
  content: string;
  createdAt: string;
}

export interface CreateReadingNoteRequest {
  bookId: string;
  content: string;
}

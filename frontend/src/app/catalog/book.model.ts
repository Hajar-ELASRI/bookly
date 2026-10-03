export interface Book {
  id: string;
  title: string;
  author: string;
  createdAt: string;
  openLibraryKey: string | null;
  coverId: number | null;
  firstPublishYear: number | null;
  readingStatus: ReadingStatus | null;
}

export interface CreateBookRequest {
  title: string;
  author: string;
}

export interface DiscoveredBook {
  workKey: string;
  title: string;
  author: string;
  coverId: number;
  firstPublishYear: number | null;
}

export type ReadingStatus = 'WANT_TO_READ' | 'READING' | 'FINISHED';

export interface BookDetails extends DiscoveredBook {
  description: string | null;
  subjects: string[];
}

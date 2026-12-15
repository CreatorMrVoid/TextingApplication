export interface AuthResponse {
  token: string;
  username: string;
  expiresInMs: number;
}

export interface UserProfile {
  id: string;
  username: string;
  createdAt: string;
  createdTopicsCount: number;
  likedTopicsCount: number;
}

export interface Topic {
  id: string;
  topicName: string;
  topicDescription: string;
  topicCreatorName: string;
  likesCount: number;
  liked: boolean;
  messageCount: number;
  createdAt: string;
}

export interface MessageItem {
  id: string;
  topicId: string;
  text: string;
  writer: string;
  createdAt: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface EssentialLinkProps {
  title: string;
  caption?: string;
  link: string;
  icon?: string;
}

export interface ApiErrorResponse {
  timestamp?: string;
  status?: number;
  error?: string;
  message?: string;
  path?: string;
  fieldErrors?: Record<string, string>;
}

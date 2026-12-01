export type Role = 'CLIENT' | 'SELLER';

export interface User {
  id: string;
  name: string;
  email: string;
  role: Role;
  avatar: string | null;
}

export interface PublicUser {
  id: string;
  name: string;
  avatar: string | null;
  role: Role;
}

export interface Product {
  id: string;
  name: string;
  description: string;
  price: number;
  quantity: number;
  userId: string;
}

export interface ProductForm {
  name: string;
  description: string;
  price: number;
  quantity: number;
}

export interface Media {
  id: string;
  productId: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
  role: Role;
}

export interface LoginResponse {
  token: string;
}

export interface ProfileForm {
  name: string;
  email: string;
}

export interface ApiError {
  status: number;
  message: string;
  errors: Record<string, string> | null;
}

export interface TokenClaims {
  sub: string;
  role: Role;
  exp: number;
}

export interface FormError {
  code: number;
  message: string;
}

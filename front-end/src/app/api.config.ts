export const API_URL = 'http://localhost:8080';

export const mediaUrl = (mediaId: string) => `${API_URL}/media/${mediaId}/file`;
export const avatarUrl = (userId: string) => `${API_URL}/users/${userId}/avatar`;

import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';

import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [provideRouter(routes), provideHttpClient()],
};

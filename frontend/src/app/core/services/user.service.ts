import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { API_ROUTES } from '../constants/api.constants';
import { UpdateUserRequest, UserProfile } from '../models/user.model';

@Injectable({ providedIn: 'root' })
export class UserService {
  private readonly http = inject(HttpClient);

  getMe(): Observable<UserProfile> {
    return this.http.get<UserProfile>(`${environment.apiUrl}${API_ROUTES.USERS.ME}`);
  }

  updateMe(payload: UpdateUserRequest): Observable<UserProfile> {
    return this.http.put<UserProfile>(`${environment.apiUrl}${API_ROUTES.USERS.ME}`, payload);
  }

  deleteMe(): Observable<void> {
    return this.http.delete<void>(`${environment.apiUrl}${API_ROUTES.USERS.ME}`);
  }

  getById(id: string): Observable<UserProfile> {
    return this.http.get<UserProfile>(`${environment.apiUrl}${API_ROUTES.USERS.BY_ID(id)}`);
  }
}

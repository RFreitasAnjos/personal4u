import { Injectable } from '@nestjs/common';
import { HttpClientService } from '../../infrastructure/http/http-cliente.service';
import { ServicesConfigService } from '../../config/services/services-config.service';
import { RegisterDto } from './dto/register.dto';
import { LoginDto } from './dto/login.dto';
import { ChangePasswordDto } from './dto/change-password.dto';
import { AuthInternalResponse } from './dto/auth-response.dto';

@Injectable()
export class AuthService {
  private readonly authUrl: string;

  constructor(
    private readonly httpClient: HttpClientService,
    servicesConfig: ServicesConfigService,
  ) {
    this.authUrl = servicesConfig.authUrl;
  }

  register(dto: RegisterDto): Promise<AuthInternalResponse> {
    return this.httpClient.post<AuthInternalResponse>(`${this.authUrl}/auth/register`, dto);
  }

  login(dto: LoginDto): Promise<AuthInternalResponse> {
    return this.httpClient.post<AuthInternalResponse>(`${this.authUrl}/auth/login`, dto);
  }

  changePassword(dto: ChangePasswordDto, authorization: string): Promise<void> {
    return this.httpClient.post<void>(
      `${this.authUrl}/auth/change-password`,
      dto,
      { headers: { authorization } },
    );
  }

  refreshToken(rawRefreshToken: string): Promise<AuthInternalResponse> {
    return this.httpClient.post<AuthInternalResponse>(
      `${this.authUrl}/auth/refresh`,
      { refreshToken: rawRefreshToken },
    );
  }

  logout(authorization: string): Promise<void> {
    return this.httpClient.post<void>(
      `${this.authUrl}/auth/logout`,
      {},
      { headers: { authorization } },
    );
  }
}

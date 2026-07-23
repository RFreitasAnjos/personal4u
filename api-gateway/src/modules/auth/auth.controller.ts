import {
  Body,
  Controller,
  Headers,
  HttpCode,
  HttpStatus,
  Post,
  Res,
  UnauthorizedException,
} from '@nestjs/common';
import type { Response } from 'express';
import { ApiOperation, ApiTags } from '@nestjs/swagger';
import { SkipThrottle } from '@nestjs/throttler';
import { Public } from '../../common/decorators/public.decorator';
import { Cookies } from '../../common/decorators/cookies.decorator';
import { AuthService } from './auth.service';
import { AuthPublicResponse } from './dto/auth-response.dto';
import { RegisterDto } from './dto/register.dto';
import { LoginDto } from './dto/login.dto';
import { ChangePasswordDto } from './dto/change-password.dto';

/** Duração do cookie de refresh token: 7 dias em milissegundos. */
const RT_MAX_AGE_MS = 7 * 24 * 60 * 60 * 1000;

@ApiTags('Auth')
@Controller('auth')
export class AuthController {
  constructor(private readonly authService: AuthService) { }

  @Post('register')
  @Public()
  @ApiOperation({ summary: 'Registrar novo usuário' })
  async register(
    @Body() dto: RegisterDto,
    @Res({ passthrough: true }) res: Response,
  ): Promise<AuthPublicResponse> {
    const result = await this.authService.register(dto);
    this.setRefreshCookie(res, result.refreshToken);
    const { refreshToken, ...publicResult } = result;
    return publicResult;
  }

  @Post('login')
  @Public()
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Autenticar usuário — retorna JWT' })
  async login(
    @Body() dto: LoginDto,
    @Res({ passthrough: true }) res: Response,
  ): Promise<AuthPublicResponse> {
    const result = await this.authService.login(dto);
    this.setRefreshCookie(res, result.refreshToken);
    const { refreshToken, ...publicResult } = result;
    return publicResult;
  }

  @Post('forgot-password')
  @Public()
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Solicitar redefinição de senha (envia e-mail)' })
  async forgotPassword(
    @Res({ passthrough: true }) res: Response,
  ): Promise<void> {
    res.status(HttpStatus.NOT_IMPLEMENTED).send('Endpoint não implementado');
  }

  @Post('refresh')
  @Public()
  @SkipThrottle()
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Renovar access token usando o refresh token (cookie)' })
  async refresh(
    @Cookies('rt') rt: string | undefined,
    @Res({ passthrough: true }) res: Response,
  ): Promise<Omit<AuthPublicResponse, 'userId'>> {
    if (!rt) throw new UnauthorizedException('Refresh token ausente');

    const result = await this.authService.refreshToken(rt);
    this.setRefreshCookie(res, result.refreshToken);
    return {
      accessToken: result.accessToken,
      tokenType: result.tokenType,
      expiresIn: result.expiresIn,
    };
  }

  @Post('change-password')
  @HttpCode(HttpStatus.OK)
  @ApiOperation({ summary: 'Alterar senha do usuário autenticado' })
  changePassword(
    @Body() dto: ChangePasswordDto,
    @Headers('authorization') authorization: string,
  ): Promise<void> {
    return this.authService.changePassword(dto, authorization);
  }

  @Post('logout')
  @HttpCode(HttpStatus.NO_CONTENT)
  @ApiOperation({ summary: 'Encerrar sessão e invalidar refresh token' })
  async logout(
    @Headers('authorization') authorization: string,
    @Res({ passthrough: true }) res: Response,
  ): Promise<void> {
    await this.authService.logout(authorization);
    res.clearCookie('rt', { path: '/api/auth' });
  }


  private setRefreshCookie(res: Response, token: string | null | undefined): void {
    if (!token) return;
    res.cookie('rt', token, {
      httpOnly: true,
      secure: process.env.NODE_ENV === 'production',
      sameSite: 'strict',
      maxAge: RT_MAX_AGE_MS,
      path: '/api/auth',
    });
  }
}

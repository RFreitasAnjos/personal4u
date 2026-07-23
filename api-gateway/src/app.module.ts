import { Module } from '@nestjs/common';
import { APP_GUARD } from '@nestjs/core';
import { ThrottlerGuard, ThrottlerModule } from '@nestjs/throttler';
import { PassportModule } from '@nestjs/passport';
import { JwtModule } from '@nestjs/jwt';
import { AppController } from './app.controller';
import { AppService } from './app.service';
import { ApplicationConfigModule } from './config/config.module';
import { LoggerConfigService } from './config/services/logger-config.service';
import { ThrottlerConfigService } from './config/services/throttler-config.service';
import { JwtConfigService } from './config/services/jwt-config.service';
import { LoggerModule } from 'nestjs-pino';
import { HttpClientModule } from './infrastructure/http/http.client.module';
import { AuthModule } from './modules/auth/auth.module';
import { UserModule } from './modules/user/user.module';
import { JwtStrategy } from './common/strategies/jwt.strategy';
import { JwtAuthGuard } from './common/guards/jwt-auth.guard';

@Module({
  imports: [
    ApplicationConfigModule,
    LoggerModule.forRootAsync({
      inject: [LoggerConfigService],
      useFactory: (logger: LoggerConfigService) => ({
        pinoHttp: {
          level: logger.level,
          redact: [
            'req.body.password',
            'req.body.newPassword',
            'req.body.currentPassword',
            'req.body.refreshToken',
          ],
          transport: logger.pretty
            ? {
                target: 'pino-pretty',
                options: {
                  colorize: true,
                  singleLine: true,
                },
              }
            : undefined,
        },
      }),
    }),
    ThrottlerModule.forRootAsync({
      inject: [ThrottlerConfigService],
      useFactory: (config: ThrottlerConfigService) => [
        {
          ttl: config.ttl * 1000,
          limit: config.limit,
        },
      ],
    }),
    HttpClientModule,
    AuthModule,
    UserModule,
    PassportModule,
    JwtModule.registerAsync({
      inject: [JwtConfigService],
      useFactory: (jwtConfig: JwtConfigService) => ({
        secret: jwtConfig.secret,
        signOptions: { expiresIn: jwtConfig.expiresIn as `${number}${'s'|'m'|'h'|'d'}` },
      }),
    }),
  ],
  controllers: [AppController],
  providers: [
    AppService,
    JwtStrategy,
    { provide: APP_GUARD, useClass: ThrottlerGuard },
    { provide: APP_GUARD, useClass: JwtAuthGuard },
  ],
})
export class AppModule {}

import compression from 'compression';
import { INestApplication } from '@nestjs/common';
import { SecurityBootstrap } from './security.bootstrap';
import { CorsBootstrap } from './cors.bootstrap';
import { ValidationBootstrap } from './validation.bootstrap';
import { SwaggerBootstrap } from './swagger.bootstrap';
import { LoggerBootstrap } from './logger.bootstrap';
import { AppConfigService } from '../config/services/app-config.service';
import { ExceptionBootstrap } from './exception.bootstrap';
import { ThrottlerBootstrap } from './throttler.bootstrap';
import { CookieBootstrap } from './cookie.bootstrap';

export class Bootstrap {
  static async configure(app: INestApplication): Promise<void> {
    const appConfig = app.get(AppConfigService);

    LoggerBootstrap.configure(app);
    ExceptionBootstrap.configure(app);
    CookieBootstrap.configure(app);
    ThrottlerBootstrap.configure(app);
    SecurityBootstrap.configure(app);
    app.use(compression());
    CorsBootstrap.configure(app);
    app.setGlobalPrefix(appConfig.prefix);
    ValidationBootstrap.configure(app);
    SwaggerBootstrap.configure(app);
  }
}
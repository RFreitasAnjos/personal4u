import { INestApplication } from '@nestjs/common';
import cookieParser = require('cookie-parser');

export class CookieBootstrap {
  static configure(app: INestApplication): void {
    app.use(cookieParser());
  }
}

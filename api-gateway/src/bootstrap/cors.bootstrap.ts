import { INestApplication } from '@nestjs/common';
import { CorsConfigService } from '../config/services/cors-config.service';

export class CorsBootstrap {
  static configure(app: INestApplication): void {
    const corsConfig = app.get(CorsConfigService);

    app.enableCors({
      origin: corsConfig.origins,
      credentials: corsConfig.credentials,
    });
  }
}
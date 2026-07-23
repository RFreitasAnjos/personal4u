import { INestApplication } from '@nestjs/common';
import { DocumentBuilder, SwaggerModule } from '@nestjs/swagger';
import { SwaggerConfigService } from '../config/services/swagger-config.service';

export class SwaggerBootstrap {
  static configure(app: INestApplication): void {
    const swaggerConfig = app.get(SwaggerConfigService);

    if (!swaggerConfig.enabled) {
      return;
    }

    const config = new DocumentBuilder()
      .setTitle(swaggerConfig.title)
      .setDescription(swaggerConfig.description)
      .setVersion(swaggerConfig.version)
      .addBearerAuth()
      .build();

    const document = SwaggerModule.createDocument(app, config);
    SwaggerModule.setup(swaggerConfig.path, app, document);
  }
}
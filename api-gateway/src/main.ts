import { Logger } from '@nestjs/common';
import { NestFactory } from '@nestjs/core';
import { AppModule } from './app.module';
import { Bootstrap } from './bootstrap/bootstrap';
import { AppConfigService } from './config/services/app-config.service';

async function bootstrap(): Promise<void> {
  const app = await NestFactory.create(AppModule);

  const appConfig = app.get(AppConfigService);

  await Bootstrap.configure(app);

  await app.listen(appConfig.port);

  const logger = new Logger('Bootstrap');
  logger.log(
    `API Gateway iniciada em http://localhost:${appConfig.port}/${appConfig.prefix}/docs`,
  );
}

bootstrap();
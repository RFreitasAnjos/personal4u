import { ValidationPipe } from "@nestjs/common/pipes/validation.pipe";

export class ValidationBootstrap {
  static async configure(app: any): Promise<void> {
    // Validação global
    app.useGlobalPipes(
      new ValidationPipe({
        whitelist: true,
        forbidNonWhitelisted: true,
        transform: true,
        transformOptions: {
          enableImplicitConversion: true,
        },
      }),
    );
  }
}
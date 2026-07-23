import helmet from "helmet";

export class SecurityBootstrap {
  static async configure(app: any): Promise<void> {
    // Segurança
    app.use(helmet());
  }
}
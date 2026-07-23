import { Inject, Injectable } from '@nestjs/common';
import { jwtConfig } from '../configuration/jwt.config';

@Injectable()
export class JwtConfigService {
  constructor(
    @Inject(jwtConfig.KEY)
    private readonly config: ReturnType<typeof jwtConfig>,
  ) {}

  get secret(): string {
    return this.config.secret;
  }

  get expiresIn(): string {
    return this.config.expiresIn;
  }
}

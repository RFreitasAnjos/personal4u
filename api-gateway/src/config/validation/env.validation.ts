import { plainToInstance, Transform, Type } from 'class-transformer';
import {
  IsBoolean,
  IsEnum,
  IsNumber,
  IsOptional,
  IsString,
  IsUrl,
  validateSync,
} from 'class-validator';
import { NodeEnvironment } from '../constants/environment.enum';

export class EnvironmentVariables {
  @IsNumber()
  @IsOptional()
  @Type(() => Number)
  PORT: number = 3000;

  @IsEnum(NodeEnvironment)
  @IsOptional()
  NODE_ENV: NodeEnvironment = NodeEnvironment.Development;

  @IsString()
  @IsOptional()
  API_PREFIX: string = 'api';

  @IsBoolean()
  @IsOptional()
  @Transform(({ value }) => {
    if (value === 'true') return true;
    if (value === 'false') return false;
    return value;
  })
  SWAGGER_ENABLED: boolean = true;

  @IsEnum(['debug', 'info', 'warn', 'error', 'silent'])
  @IsOptional()
  LOGGER_LEVEL: string = 'info';

  @IsBoolean()
  @IsOptional()
  @Transform(({ value }) => {
    if (value === 'true') return true;
    if (value === 'false') return false;
    return value;
  })
  LOGGER_PRETTY: boolean = false;

  @IsNumber()
  @IsOptional()
  @Type(() => Number)
  THROTTLER_TTL: number = 60;

  @IsNumber()
  @IsOptional()
  @Type(() => Number)
  THROTTLER_LIMIT: number = 100;

  @IsNumber()
  @IsOptional()
  @Type(() => Number)
  HTTPCLIENT_TIMEOUT: number = 5000;

  @IsNumber()
  @IsOptional()
  @Type(() => Number)
  HTTPCLIENT_MAX_REDIRECTS: number = 3;

  @IsString()
  JWT_SECRET!: string;

  @IsString()
  @IsOptional()
  JWT_EXPIRES_IN: string = '1d';

  @IsUrl({ require_tld: false })
  AUTH_SERVICE_URL!: string;

  @IsUrl({ require_tld: false })
  USER_SERVICE_URL!: string;

  @IsUrl({ require_tld: false })
  ORDER_SERVICE_URL!: string;
}

export function validateEnvironment(config: Record<string, unknown>): EnvironmentVariables {
  const validated = plainToInstance(EnvironmentVariables, config, {
    enableImplicitConversion: true,
  });

  const errors = validateSync(validated, { skipMissingProperties: false });

  if (errors.length > 0) {
    const messages = errors
      .map((e) => Object.values(e.constraints ?? {}).join(', '))
      .join('\n  ');

    throw new Error(`Application failed to start. Environment validation failed:\n  ${messages}`);
  }

  return validated;
}

import { Module } from '@nestjs/common';
import { HttpClientModule } from '../../infrastructure/http/http.client.module';
import { AuthController } from './auth.controller';
import { AuthService } from './auth.service';

@Module({
  imports: [HttpClientModule],
  controllers: [AuthController],
  providers: [AuthService],
})
export class AuthModule {}

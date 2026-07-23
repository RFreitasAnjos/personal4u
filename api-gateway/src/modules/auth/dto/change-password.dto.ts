import { ApiProperty } from '@nestjs/swagger';
import { IsString, MinLength } from 'class-validator';

export class ChangePasswordDto {
  @ApiProperty({ example: 'Senha@123' })
  @IsString()
  currentPassword: string;

  @ApiProperty({ example: 'NovaSenha@456', minLength: 8 })
  @IsString()
  @MinLength(8)
  newPassword: string;
}

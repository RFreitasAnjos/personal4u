import {
  Body,
  Controller,
  Delete,
  Get,
  Headers,
  HttpCode,
  HttpStatus,
  Param,
  Put,
  Request,
  UseGuards,
} from '@nestjs/common';
import { ApiBearerAuth, ApiOperation, ApiParam, ApiTags } from '@nestjs/swagger';
import { ForbiddenException } from '@nestjs/common';
import { JwtAuthGuard } from '../../common/guards/jwt-auth.guard';
import { JwtPayload } from '../../common/strategies/jwt.strategy';
import { UserService } from './user.service';
import { UpdateUserDto } from './dto/update-user.dto';

@ApiTags('Users')
@ApiBearerAuth()
@UseGuards(JwtAuthGuard)
@Controller('users')
export class UserController {
  constructor(private readonly userService: UserService) { }

  @Get('me')
  @ApiOperation({ summary: 'Dados do usuário autenticado' })
  getMe(
    @Request() req: { user: JwtPayload },
    @Headers('authorization') authorization: string,
  ): Promise<unknown> {
    return this.userService.getMe(authorization);
  }

  @Put('me')
  @ApiOperation({ summary: 'Atualizar dados do usuário autenticado' })
  updateMe(
    @Body() dto: UpdateUserDto,
    @Request() req: { user: JwtPayload },
    @Headers('authorization') authorization: string,
  ): Promise<unknown> {
    return this.userService.updateMe(dto, authorization);
  }

  @Delete('me')
  @HttpCode(HttpStatus.NO_CONTENT)
  @ApiOperation({ summary: 'Desativar conta do usuário autenticado' })
  deleteMe(
    @Request() req: { user: JwtPayload },
    @Headers('authorization') authorization: string,
  ): Promise<void> {
    return this.userService.deleteMe(authorization);
  }

  @Get(':id')
  getById(
    @Param('id') id: string,
    @Request() req: { user: JwtPayload },
    @Headers('authorization') authorization: string,
  ): Promise<unknown> {
    if (req.user.sub !== id && req.user.role !== 'ADMIN') {
      throw new ForbiddenException('Acesso negado');
    }
    return this.userService.getById(id, authorization);
  }
}

import { Injectable } from '@nestjs/common';
import { HttpClientService } from '../../infrastructure/http/http-cliente.service';
import { ServicesConfigService } from '../../config/services/services-config.service';
import { UpdateUserDto } from './dto/update-user.dto';

@Injectable()
export class UserService {
  private readonly userUrl: string;

  constructor(
    private readonly httpClient: HttpClientService,
    servicesConfig: ServicesConfigService,
  ) {
    this.userUrl = servicesConfig.userUrl;
  }

  getMe(authorization: string): Promise<unknown> {
    return this.httpClient.get(
      `${this.userUrl}/users/me`,
      { headers: { authorization } },
    );
  }

  getById(id: string, authorization: string): Promise<unknown> {
    return this.httpClient.get(
      `${this.userUrl}/users/${id}`,
      { headers: { authorization } },
    );
  }

  updateMe(dto: UpdateUserDto, authorization: string): Promise<unknown> {
    return this.httpClient.put(
      `${this.userUrl}/users/me`,
      dto,
      { headers: { authorization } },
    );
  }

  deleteMe(authorization: string): Promise<void> {
    return this.httpClient.delete(
      `${this.userUrl}/users/me`,
      { headers: { authorization } },
    );
  }
}

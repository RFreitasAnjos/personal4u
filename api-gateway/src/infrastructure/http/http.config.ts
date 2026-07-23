/**
 * Opções repassadas a cada chamada do HttpClientService.
 * Os controllers extraem os headers da requisição original
 * (ex: Authorization) e passam aqui para que sejam encaminhados
 * ao microsserviço de destino.
 */
export interface ProxyRequestOptions {
  /** Headers a encaminhar para o microsserviço (ex: Authorization). */
  headers?: Record<string, string>;
  /** Query params adicionais (GET / DELETE). */
  params?: Record<string, string | number | boolean>;
}

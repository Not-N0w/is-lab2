import { map, Observable, of, switchMap } from 'rxjs';
import type { YandexLoginConfig } from '../../service/AuthService';

interface YandexToken {
  access_token: string;
  state: string;
}

declare const YaAuthSuggest: {
  init(
    params: { client_id: string; redirect_uri: string; state: string; response_type: 'token' },
    origin: string,
    button: { view: 'button'; parentId: string; buttonTheme: 'light'; buttonSize: 'm'; buttonView: 'main' },
  ): Promise<{ handler(): Promise<YandexToken> }>;
};

function loadSdk(): Observable<void> {
  if (typeof YaAuthSuggest !== 'undefined') return of(undefined);

  return new Observable(subscriber => {
    const script = document.createElement('script');
    script.src = 'https://yastatic.net/s3/passport-sdk/autofill/v1/sdk-suggest-with-polyfills-latest.js';
    script.onload = () => {
      subscriber.next();
      subscriber.complete();
    };
    script.onerror = () => subscriber.error(new Error('Could not load Yandex ID'));
    document.head.appendChild(script);
    return () => script.remove();
  });
}

export function showYandexButton({ clientId, redirectUri, state }: YandexLoginConfig) {
  if (new URL(redirectUri).origin !== location.origin) {
    throw new Error('Open the app at ' + new URL(redirectUri).origin + ' to sign in with Yandex');
  }
  document.getElementById('yandex-button')?.replaceChildren();
  const params = { client_id: clientId, redirect_uri: redirectUri, response_type: 'token', state } as const;
  const button = { view: 'button', parentId: 'yandex-button', buttonTheme: 'light', buttonSize: 'm', buttonView: 'main' } as const;

  return loadSdk().pipe(
    switchMap(() => YaAuthSuggest.init(params, location.origin, button)),
    switchMap(sdk => sdk.handler()),
    map(result => {
      localStorage.removeItem('Ya.Oauth.Sdk.Token');
      localStorage.removeItem('Ya.Oauth.Sdk.TokenExpireTime');
      return { accessToken: result.access_token, state: result.state };
    }),
  );
}

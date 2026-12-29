interface EitaaWebApp {
  readonly initData?: string;
  ready(): void;
}

declare global {
  interface Window {
    Eitaa?: {
      WebApp?: EitaaWebApp;
    };
  }
}

interface MeResponse {
  id: number;
  fullName: string;
}

export async function loginWithEitaa(): Promise<MeResponse> {
  const initData = window.Eitaa?.WebApp?.initData;

  if (!initData) {
    throw new Error('برای ورود، سپار را از داخل برنامک ایتا باز کنید.');
  }

  const response = await fetch('/api/auth/eitaa', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    credentials: 'same-origin',
    body: JSON.stringify({ initData }),
  });

  if (!response.ok) {
    if (response.status === 401) {
      throw new Error('اطلاعات ورود ایتا معتبر نیست یا اعتبار آن به پایان رسیده است.');
    }
    throw new Error('ارتباط با سرور سپار برقرار نشد.');
  }

  return (await response.json()) as MeResponse;
}

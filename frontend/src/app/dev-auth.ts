import type { Instructor } from './types';

export async function loginWithDevelopmentMock(): Promise<Instructor> {
  const response = await fetch('/api/dev/auth', {
    method: 'POST',
    credentials: 'same-origin',
  });

  if (!response.ok) {
    throw new Error('ورود آزمایشی انجام نشد. مطمئن شوید بک‌اند با پروفایل dev اجرا شده است.');
  }

  return (await response.json()) as Instructor;
}

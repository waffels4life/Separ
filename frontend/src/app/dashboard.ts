import type { Instructor } from './types';

interface AssignmentResponse {
  id: number;
  title: string;
  shareToken: string;
}

interface RosterImportResponse {
  assignmentId: number;
  imported: number;
}

interface ApiError {
  message?: string;
  errors?: Array<{
    row?: number;
    column?: string;
    message?: string;
  }>;
}

const app = document.querySelector<HTMLDivElement>('#app');

function escapeHtml(value: string): string {
  return value.replace(/[&<>"']/g, (character) => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;',
  })[character] ?? character);
}

function showMessage(element: HTMLElement, message: string, isError = false): void {
  element.textContent = message;
  element.classList.toggle('form-message--error', isError);
  element.hidden = false;
}

async function readError(response: Response): Promise<string> {
  const payload = await response.json().catch(() => ({})) as ApiError;

  if (payload.errors?.length) {
    return payload.errors
      .map((error) => `ردیف ${error.row ?? '؟'}، ${error.column ?? 'ستون نامشخص'}: ${error.message ?? 'داده نامعتبر'}`)
      .join('؛ ');
  }

  return payload.message ?? 'درخواست انجام نشد. دوباره تلاش کنید.';
}

export function renderDashboard(instructor: Instructor): void {
  if (!app) {
    throw new Error('Application root element not found.');
  }

  app.innerHTML = `
    <div class="dashboard-shell">
      <header class="dashboard-header">
        <a class="brand" href="/" aria-label="سپار">
          <span class="brand-mark" aria-hidden="true">س</span>
          <span class="brand-name">سپار</span>
        </a>
        <span class="dashboard-user">${escapeHtml(instructor.fullName)}</span>
      </header>

      <main class="dashboard-main">
        <div class="dashboard-intro">
          <span class="eyebrow">فضای مدیریت استاد</span>
          <h1>تکلیف تازه‌ای <em>تعریف کنید.</em></h1>
          <p>مشخصات تکلیف را وارد کنید؛ در مرحلهٔ بعد فهرست دانشجویان را بارگذاری می‌کنید.</p>
        </div>

        <section class="workflow-card" aria-labelledby="assignment-heading">
          <div class="workflow-step">مرحلهٔ ۱ از ۲</div>
          <h2 id="assignment-heading">مشخصات تکلیف</h2>
          <form id="assignment-form" class="dashboard-form">
            <label>
              عنوان تکلیف
              <input name="title" type="text" maxlength="200" required placeholder="مثلاً پروژهٔ پایانی پایگاه داده" />
            </label>
            <label>
              توضیحات <span class="optional-label">اختیاری</span>
              <textarea name="description" rows="3" placeholder="توضیحات یا نکات لازم برای دانشجویان"></textarea>
            </label>
            <div class="form-row">
              <label>
                مهلت تحویل
                <input name="deadline" type="datetime-local" required />
              </label>
              <label>
                حداکثر نمره
                <input name="maxScore" type="number" min="0.01" max="999.99" step="0.01" value="20" required />
              </label>
            </div>
            <p id="assignment-message" class="form-message" role="status" hidden></p>
            <button class="button button--primary" type="submit">ثبت تکلیف و ادامه <span aria-hidden="true">←</span></button>
          </form>
        </section>

        <p class="dashboard-footnote">اطلاعات تکلیف پس از ثبت ذخیره می‌شود. بارگذاری فهرست دانشجویان در مرحلهٔ بعد انجام خواهد شد.</p>
      </main>
    </div>
  `;

  const form = document.querySelector<HTMLFormElement>('#assignment-form');
  const message = document.querySelector<HTMLParagraphElement>('#assignment-message');

  form?.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (!form || !message) return;

    const submitButton = form.querySelector<HTMLButtonElement>('button[type="submit"]');
    const formData = new FormData(form);
    const deadlineValue = String(formData.get('deadline') ?? '');
    const maxScore = Number(formData.get('maxScore'));

    if (!deadlineValue || !Number.isFinite(maxScore)) {
      showMessage(message, 'لطفاً همهٔ اطلاعات الزامی را درست وارد کنید.', true);
      return;
    }

    submitButton?.setAttribute('disabled', 'true');
    message.hidden = true;

    try {
      const response = await fetch('/api/assignments', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'same-origin',
        body: JSON.stringify({
          title: String(formData.get('title') ?? '').trim(),
          description: String(formData.get('description') ?? '').trim() || null,
          deadline: new Date(deadlineValue).toISOString(),
          maxScore,
        }),
      });

      if (!response.ok) {
        throw new Error(await readError(response));
      }

      const assignment = await response.json() as AssignmentResponse;
      renderRosterStep(assignment);
    } catch (error: unknown) {
      showMessage(message, error instanceof Error ? error.message : 'ثبت تکلیف انجام نشد.', true);
      submitButton?.removeAttribute('disabled');
    }
  });
}

function renderRosterStep(assignment: AssignmentResponse): void {
  if (!app) return;

  app.innerHTML = `
    <div class="dashboard-shell">
      <header class="dashboard-header">
        <a class="brand" href="/" aria-label="سپار">
          <span class="brand-mark" aria-hidden="true">س</span>
          <span class="brand-name">سپار</span>
        </a>
        <span class="dashboard-user">تکلیف شمارهٔ ${assignment.id}</span>
      </header>

      <main class="dashboard-main">
        <div class="dashboard-intro">
          <span class="eyebrow">تکلیف ثبت شد</span>
          <h1>حالا نوبت <em>فهرست دانشجویان است.</em></h1>
          <p>برای تکلیف «${escapeHtml(assignment.title)}» فایل اکسل دانشجویان را بارگذاری کنید.</p>
        </div>

        <section class="workflow-card" aria-labelledby="roster-heading">
          <div class="workflow-step">مرحلهٔ ۲ از ۲</div>
          <h2 id="roster-heading">بارگذاری فهرست کلاس</h2>
          <div class="template-download">
            <div>
              <strong>قالب استاندارد سپار</strong>
              <p>فایل نمونه را دریافت کنید و اطلاعات دانشجویان را در برگهٔ Roster وارد کنید.</p>
            </div>
            <a class="button button--outline" href="/api/roster/template" download>دریافت قالب اکسل</a>
          </div>

          <form id="roster-form" class="dashboard-form">
            <label class="file-picker">
              فایل اکسل کلاس
              <input name="file" type="file" accept=".xlsx,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" required />
              <span class="file-picker-hint">فقط فایل .xlsx، حداکثر ۲ مگابایت</span>
            </label>
            <p id="roster-message" class="form-message" role="status" hidden></p>
            <button class="button button--primary" type="submit">بارگذاری فهرست <span aria-hidden="true">←</span></button>
          </form>
        </section>
      </main>
    </div>
  `;

  const form = document.querySelector<HTMLFormElement>('#roster-form');
  const message = document.querySelector<HTMLParagraphElement>('#roster-message');

  form?.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (!form || !message) return;

    const input = form.elements.namedItem('file') as HTMLInputElement | null;
    const file = input?.files?.[0];
    const submitButton = form.querySelector<HTMLButtonElement>('button[type="submit"]');

    if (!file) {
      showMessage(message, 'ابتدا فایل اکسل را انتخاب کنید.', true);
      return;
    }
    if (!file.name.toLowerCase().endsWith('.xlsx')) {
      showMessage(message, 'فرمت فایل باید XLSX باشد.', true);
      return;
    }
    if (file.size > 2 * 1024 * 1024) {
      showMessage(message, 'حجم فایل نباید بیشتر از ۲ مگابایت باشد.', true);
      return;
    }

    const body = new FormData();
    body.append('file', file);
    submitButton?.setAttribute('disabled', 'true');
    message.hidden = true;

    try {
      const response = await fetch(`/api/assignments/${assignment.id}/roster`, {
        method: 'PUT',
        credentials: 'same-origin',
        body,
      });

      if (!response.ok) {
        throw new Error(await readError(response));
      }

      const result = await response.json() as RosterImportResponse;
      const shareUrl = `${window.location.origin}/assignment/${encodeURIComponent(assignment.shareToken)}`;
      app!.innerHTML = `
        <div class="dashboard-shell">
          <header class="dashboard-header">
            <a class="brand" href="/" aria-label="سپار"><span class="brand-mark">س</span><span class="brand-name">سپار</span></a>
            <span class="dashboard-user">تکلیف شمارهٔ ${result.assignmentId}</span>
          </header>
          <main class="dashboard-main">
            <section class="workflow-card workflow-success">
              <span class="eyebrow">مرحلهٔ ثبت تکمیل شد</span>
              <h1>فهرست کلاس <em>دریافت شد.</em></h1>
              <p>تکلیف «${escapeHtml(assignment.title)}» با موفقیت ایجاد شد و اطلاعات ${result.imported} دانشجو ثبت شد.</p>
              <p class="dashboard-footnote">شناسهٔ تکلیف: ${result.assignmentId}</p>
              <div class="share-panel">
                <strong>لینک اختصاصی تکلیف</strong>
                <p>این لینک را برای دانشجویان ارسال کنید.</p>
                <div class="share-link-row">
                  <input id="assignment-share-link" type="text" readonly value="${escapeHtml(shareUrl)}" aria-label="لینک اختصاصی تکلیف" />
                  <button id="copy-assignment-link" class="button button--primary" type="button">کپی لینک</button>
                </div>
                <p id="share-copy-message" class="form-message" role="status" hidden></p>
              </div>
            </section>
          </main>
        </div>
      `;

      const copyButton = document.querySelector<HTMLButtonElement>('#copy-assignment-link');
      const copyMessage = document.querySelector<HTMLParagraphElement>('#share-copy-message');
      copyButton?.addEventListener('click', async () => {
        try {
          await navigator.clipboard.writeText(shareUrl);
          if (copyMessage) showMessage(copyMessage, 'لینک تکلیف کپی شد.');
        } catch {
          const linkInput = document.querySelector<HTMLInputElement>('#assignment-share-link');
          linkInput?.select();
          if (copyMessage) showMessage(copyMessage, 'کپی خودکار ممکن نیست؛ لینک انتخاب شده را کپی کنید.', true);
        }
      });
    } catch (error: unknown) {
      showMessage(message, error instanceof Error ? error.message : 'بارگذاری فایل انجام نشد.', true);
      submitButton?.removeAttribute('disabled');
    }
  });
}

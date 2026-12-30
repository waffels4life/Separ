import '../styles/main.scss';
import { loginWithEitaa } from './eitaa-auth';
import { renderDashboard } from './dashboard';
import { loginWithDevelopmentMock } from './dev-auth';

const app = document.querySelector<HTMLDivElement>('#app');

if (!app) {
  throw new Error('Application root element not found.');
}

const developmentLoginButton = import.meta.env.DEV
  ? '<button class="button button--outline" type="button" data-development-login>ورود آزمایشی</button>'
  : '';

interface PublicAssignment {
  title: string;
  description: string | null;
  deadline: string;
  maxScore: number;
}

function escapeHtml(value: string): string {
  return value.replace(/[&<>"']/g, (character) => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;',
  })[character] ?? character);
}

async function renderPublicAssignment(shareToken: string): Promise<void> {
  app!.innerHTML = '<main class="public-assignment"><p>در حال دریافت اطلاعات تکلیف...</p></main>';

  try {
    const response = await fetch(`/api/public/assignments/${encodeURIComponent(shareToken)}`);
    if (!response.ok) {
      throw new Error(response.status === 404 ? 'این لینک معتبر نیست یا تکلیف غیرفعال شده است.' : 'دریافت اطلاعات تکلیف انجام نشد.');
    }

    const assignment = await response.json() as PublicAssignment;
    const deadline = new Intl.DateTimeFormat('fa-IR', {
      dateStyle: 'long',
      timeStyle: 'short',
    }).format(new Date(assignment.deadline));

    app!.innerHTML = `
      <main class="public-assignment">
        <a class="brand" href="/" aria-label="سپار"><span class="brand-mark">س</span><span class="brand-name">سپار</span></a>
        <section class="workflow-card public-assignment-card">
          <span class="eyebrow">اطلاعات تکلیف</span>
          <h1>${escapeHtml(assignment.title)}</h1>
          ${assignment.description ? `<p>${escapeHtml(assignment.description)}</p>` : ''}
          <dl>
            <div><dt>مهلت تحویل</dt><dd>${escapeHtml(deadline)}</dd></div>
            <div><dt>حداکثر نمره</dt><dd>${escapeHtml(String(assignment.maxScore))}</dd></div>
          </dl>
          <p class="dashboard-footnote">برای ارسال فایل، ادامهٔ فرایند از طریق حساب دانشجویی ایتا در دسترس خواهد بود.</p>
        </section>
      </main>
    `;
  } catch (error: unknown) {
    app!.innerHTML = `
      <main class="public-assignment">
        <a class="brand" href="/" aria-label="سپار"><span class="brand-mark">س</span><span class="brand-name">سپار</span></a>
        <section class="workflow-card public-assignment-card">
          <h1>دسترسی به تکلیف ممکن نیست.</h1>
          <p>${escapeHtml(error instanceof Error ? error.message : 'خطای نامشخص')}</p>
        </section>
      </main>
    `;
  }
}

app.innerHTML = `
  <div class="site-shell">
    <header class="site-header">
      <a class="brand" href="#" aria-label="سپار، صفحه اصلی">
        <span class="brand-mark" aria-hidden="true">س</span>
        <span class="brand-name">سپار</span>
      </a>

      <nav class="main-nav" aria-label="ناوبری اصلی">
        <a href="#how-it-works">روش کار</a>
        <a href="#features">امکانات</a>
      </nav>

      <a class="button button--outline header-login" href="#instructor" data-eitaa-login>ورود استاد</a>
      ${developmentLoginButton}
    </header>

    <main>
      <section class="hero">
        <div class="hero-copy">
          <span class="eyebrow"><span class="eyebrow-line"></span> برای نظم بیشتر در کارهای دانشگاهی</span>
          <h1>تحویل پروژه‌ها،<br /><em>بی‌دردسرتر</em> از همیشه.</h1>
          <p class="hero-description">
            سپار راهی ساده برای تعریف پروژه، دریافت فایل‌های دانشجویان و پیگیری وضعیت تحویل‌هاست.
            همه‌چیز مرتب، در یک جا.
          </p>
          <div class="hero-actions">
            <a class="button button--primary" href="#instructor" data-eitaa-login>شروع کار با سپار <span aria-hidden="true">←</span></a>
            <a class="text-link" href="#how-it-works">ببینید چطور کار می‌کند</a>
          </div>
          <div class="hero-note">
            <span class="note-dot"></span>
            بدون نیاز به ساخت حساب برای دانشجویان
          </div>
        </div>

        <div class="hero-art" aria-label="نمایی انتزاعی از مرتب‌سازی و دریافت پروژه‌ها">
          <div class="paper-sheet paper-sheet--back"></div>
          <div class="paper-sheet paper-sheet--front">
            <div class="sheet-topline"><span>سپار / پروژه‌ها</span><span>۰۱ — ۰۳</span></div>
            <div class="sheet-heading">گزارش وضعیت<br />تحویل پروژه</div>
            <div class="sheet-rule"></div>
            <div class="submission-row">
              <span class="row-index">۰۱</span><span class="row-name">طراحی پایگاه داده</span><span class="status status--done">دریافت شد</span>
            </div>
            <div class="submission-row">
              <span class="row-index">۰۲</span><span class="row-name">تحلیل سیستم</span><span class="status status--pending">در انتظار</span>
            </div>
            <div class="submission-row">
              <span class="row-index">۰۳</span><span class="row-name">ساخت نمونه اولیه</span><span class="status status--done">دریافت شد</span>
            </div>
            <div class="sheet-footer"><span>آخرین به‌روزرسانی</span><strong>همین حالا</strong></div>
          </div>
          <div class="art-stamp"><span>سادگی</span><span>در هر</span><strong>تحویل</strong></div>
          <span class="art-spark" aria-hidden="true">✳</span>
        </div>
      </section>

      <section class="trust-strip" aria-label="ویژگی‌های اصلی">
        <span>برای استادها طراحی شده</span><span class="strip-divider"></span>
        <span>فرایند روشن برای دانشجوها</span><span class="strip-divider"></span>
        <span>همه فایل‌ها، یک‌جا</span>
      </section>

      <section class="how-section section-block" id="how-it-works">
        <div class="section-intro">
          <span class="eyebrow">از شروع تا دریافت</span>
          <h2>سه قدم ساده.<br /><em>یک فرایند مرتب.</em></h2>
        </div>
        <div class="steps-grid">
          <article class="step-card"><span class="step-number">۰۱</span><h3>پروژه را تعریف کنید</h3><p>عنوان، توضیحات، فهرست دانشجویان و مهلت تحویل را مشخص کنید.</p></article>
          <article class="step-card"><span class="step-number">۰۲</span><h3>پیوند را بفرستید</h3><p>لینک اختصاصی پروژه را در اختیار دانشجویان قرار دهید تا به صفحه تحویل برسند.</p></article>
          <article class="step-card"><span class="step-number">۰۳</span><h3>تحویل‌ها را دریافت کنید</h3><p>وضعیت ارسال‌ها را ببینید و فایل‌های دریافت‌شده را یک‌جا دانلود کنید.</p></article>
        </div>
      </section>

      <section class="features-section section-block" id="features">
        <div class="features-heading">
          <span class="eyebrow">کمتر پیگیری کنید، بیشتر پیش ببرید</span>
          <h2>جزئیات کوچک،<br /><em>تفاوت‌های بزرگ.</em></h2>
        </div>
        <div class="feature-list">
          <article class="feature-item"><span class="feature-index">۱</span><div><h3>فهرست دانشجویان مشخص</h3><p>دسترسی به تحویل پروژه بر اساس فهرستی که استاد ثبت کرده کنترل می‌شود.</p></div></article>
          <article class="feature-item"><span class="feature-index">۲</span><div><h3>مهلت تحویل شفاف</h3><p>زمان پایان هر پروژه از ابتدا مشخص است و وضعیت تحویل‌ها قابل پیگیری می‌ماند.</p></div></article>
          <article class="feature-item"><span class="feature-index">۳</span><div><h3>مدیریت فایل‌ها در یک مکان</h3><p>به‌جای جست‌وجو در پیام‌ها و پوشه‌های پراکنده، همه فایل‌ها کنار همان پروژه هستند.</p></div></article>
        </div>
      </section>

      <section class="closing-section" id="instructor">
        <div><span class="eyebrow">یک شروع مرتب</span><h2>پروژه بعدی را<br /><em>با سپار شروع کنید.</em></h2></div>
        <a class="button button--light" href="#instructor" data-eitaa-login>ورود استاد <span aria-hidden="true">←</span></a>
      </section>
    </main>

    <footer class="site-footer"><a class="brand brand--footer" href="#"><span class="brand-mark">س</span><span class="brand-name">سپار</span></a><span>راهی آرام‌تر برای مدیریت تحویل پروژه‌ها.</span><span>© سپار</span></footer>
  </div>
`;


const publicAssignmentMatch = window.location.pathname.match(/^\/assignment\/([A-Za-z0-9_-]+)\/?$/);

if (publicAssignmentMatch) {
  void renderPublicAssignment(publicAssignmentMatch[1]);
} else {
  const loginButtons = document.querySelectorAll<HTMLAnchorElement>('[data-eitaa-login]');

  loginButtons.forEach((button) => {
    button.addEventListener('click', async (event) => {
      event.preventDefault();
      button.setAttribute('aria-busy', 'true');

      try {
        const instructor = await loginWithEitaa();
        renderDashboard(instructor);
      } catch (error: unknown) {
        window.alert(error instanceof Error ? error.message : 'ورود به سپار انجام نشد.');
      } finally {
        button.removeAttribute('aria-busy');
      }
    });
  });


  const developmentLogin = document.querySelector<HTMLButtonElement>('[data-development-login]');

  developmentLogin?.addEventListener('click', async () => {
    developmentLogin.disabled = true;

    try {
      const instructor = await loginWithDevelopmentMock();
      renderDashboard(instructor);
    } catch (error: unknown) {
      window.alert(error instanceof Error ? error.message : 'ورود آزمایشی انجام نشد.');
    } finally {
      developmentLogin.disabled = false;
    }
  });
}

window.Eitaa?.WebApp?.ready();

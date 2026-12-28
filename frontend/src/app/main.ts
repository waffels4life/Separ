
import '../styles/main.scss';

const app = document.querySelector<HTMLDivElement>('#app');

if (!app) {
    throw new Error('Application root element not found.');
}

app.innerHTML = `
  <main>
    <h1>Separ</h1>
    <p>Probably nothing.</p>
  </main>
`;

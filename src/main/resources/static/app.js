const form = document.querySelector('form');
const field = document.querySelector('#url');
const statusLine = document.querySelector('output');
const submit = document.querySelector('#submit');
const sample = document.querySelector('#sample');
const result = document.querySelector('#result');
const link = document.querySelector('#link');
const copy = document.querySelector('#copy');

function resetResult() {
  statusLine.textContent = '';
  result.hidden = true;
}
field.oninput = resetResult;
sample.onclick = () => {
  resetResult();
  field.value = 'https://example.com/?project=snip&source=portfolio&campaign=make-a-long-story-short';
  field.focus();
};
form.onsubmit = async event => {
  event.preventDefault();
  resetResult();
  submit.disabled = field.disabled = sample.disabled = true;
  statusLine.textContent = 'Creating your link… The demo can take a minute to wake up.';
  try {
    const origin = window.apiOrigin || location.origin;
    const response = await fetch(origin + '/api/v1/url/shorten', {
      method: 'POST', headers: {'Content-Type':'application/json'},
      body: JSON.stringify({url:field.value.trim()}),
      signal: AbortSignal.timeout(90000)
    });
    if (response.status === 400 || response.status === 429) {
      statusLine.textContent = response.status === 400
        ? 'Use an HTTPS address on one of the two demo sites.'
        : 'Demo limit reached. Please try again later.';
      return;
    }
    if (!response.ok) throw new Error();
    const {shortUrl} = await response.json();
    if (new URL(shortUrl).origin !== origin) throw new Error();
    link.href = link.textContent = shortUrl;
    result.hidden = false;
    statusLine.textContent = 'Your temporary link is ready.';
  } catch {
    statusLine.textContent = 'Couldn’t reach the demo. Wait a minute and select Snip it to retry.';
  } finally {
    submit.disabled = field.disabled = sample.disabled = false;
  }
};
copy.onclick = async () => {
  try {
    await navigator.clipboard.writeText(link.href);
    statusLine.textContent = 'Copied!';
  } catch {
    window.getSelection().selectAllChildren(link);
    statusLine.textContent = 'Link selected. Use your device’s Copy command.';
  }
};

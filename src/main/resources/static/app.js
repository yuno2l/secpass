'use strict';

const pwd = document.getElementById('pwd');
const bar = document.getElementById('bar');
const label = document.getElementById('label');
const tips = document.getElementById('tips');
const out = document.getElementById('out');
let timer = null;

function reset() {
  bar.className = 'bar s0';
  label.textContent = '';
  tips.textContent = '';
}

function show(data) {
  bar.className = `bar s${data.score}`;
  label.textContent = data.label;
  tips.textContent = '';
  for (const tip of data.tips) {
    const li = document.createElement('li');
    li.textContent = tip;
    tips.appendChild(li);
  }
}

async function check() {
  if (!pwd.value) {
    reset();
    return;
  }
  try {
    const res = await fetch('/api/strength', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ value: pwd.value })
    });
    if (!res.ok) {
      throw new Error('bad request');
    }
    show(await res.json());
  } catch {
    label.textContent = 'Error';
  }
}

async function generate() {
  const len = document.getElementById('len').value;
  try {
    const res = await fetch(`/api/generate?length=${encodeURIComponent(len)}`);
    if (!res.ok) {
      throw new Error('bad request');
    }
    out.value = (await res.json()).value;
  } catch {
    out.value = 'Length must be between 8 and 128';
  }
}

pwd.addEventListener('input', () => {
  clearTimeout(timer);
  timer = setTimeout(check, 250);
});

document.getElementById('toggle').addEventListener('click', (e) => {
  const hidden = pwd.type === 'password';
  pwd.type = hidden ? 'text' : 'password';
  e.target.textContent = hidden ? 'Hide' : 'Show';
});

document.getElementById('gen').addEventListener('click', generate);

document.getElementById('copy').addEventListener('click', () => {
  if (out.value && navigator.clipboard) {
    navigator.clipboard.writeText(out.value);
  }
});

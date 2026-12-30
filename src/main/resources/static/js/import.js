const input = document.getElementById('file');
const zone = input.closest('.dropZone');
const text = document.getElementById('dropText');
const original = text.innerHTML;

['dragenter', 'dragover'].forEach(name =>
    input.addEventListener(name, () => zone.classList.add('over')));
['dragleave', 'drop'].forEach(name =>
    input.addEventListener(name, () => zone.classList.remove('over')));

input.addEventListener('change', () => {
    zone.classList.remove('ready');
    const file = input.files[0];
    if (!file) {
        text.innerHTML = original;
        return;
    }
    const ok = file.name.toLowerCase().endsWith('.xlsx') && file.size <= 5 * 1024 * 1024;
    text.textContent = ok ? file.name : 'Please choose an .xlsx file under 5 MB';
    if (!ok) input.value = '';
    if (ok) zone.classList.add('ready');
});
const form = input.closest('form');
const button = form.querySelector('.upload');

form.addEventListener('submit', () => {
    button.disabled = true;
    button.textContent = 'Importing…';
});
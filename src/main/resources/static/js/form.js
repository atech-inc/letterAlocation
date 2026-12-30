const form = document.getElementById('personForm');
const steps = [...form.querySelectorAll('.step')];
const marks = [...document.querySelectorAll('.stepper li')];
const back = document.getElementById('back');
const next = document.getElementById('next');
const save = document.getElementById('save');
let current = 0;

function show(i) {
    current = i;
    steps.forEach((step, n) => step.hidden = n !== i);
    marks.forEach((li, n) => {
        li.classList.toggle('done', n < i);
        li.classList.toggle('current', n === i);
    });
    back.hidden = i === 0;
    next.hidden = i === steps.length - 1;
    save.hidden = i !== steps.length - 1;
}

const fields = step => [...step.querySelectorAll('input, select, textarea')];
const valid = step => fields(step).every(f => f.reportValidity());

back.onclick = () => show(current - 1);
next.onclick = () => { if (valid(steps[current])) show(current + 1); };

form.addEventListener('keydown', e => {
    if (e.key === 'Enter' && e.target.matches('input') && current < steps.length - 1) {
        e.preventDefault();
        next.click();
    }
});

save.onclick = e => {
    const bad = steps.findIndex(s => fields(s).some(f => !f.checkValidity()));
    if (bad >= 0) {
        e.preventDefault();
        show(bad);
        valid(steps[bad]);
    }
};

show(0);

document.querySelectorAll('.amountPreview').forEach(preview => {
    const input = preview.closest('label').querySelector('input');

    function update() {
        preview.textContent = input.value === ''
            ? ''
            : '₦' + Number(input.value).toLocaleString('en-NG', {
                  minimumFractionDigits: 2,
                  maximumFractionDigits: 2
              });
    }

    input.addEventListener('input', update);
    update();   // shows saved amounts when editing
});
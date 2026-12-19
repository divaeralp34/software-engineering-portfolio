// Keyboard shortcuts for the quiz page: T = True, F = False, Enter = next question.
document.addEventListener('keydown', function (event) {
    if (event.ctrlKey || event.metaKey || event.altKey) { return; }
    var tag = document.activeElement ? document.activeElement.tagName : '';
    if (tag === 'INPUT' || tag === 'SELECT' || tag === 'TEXTAREA') { return; }

    var key = event.key.toLowerCase();
    var target = null;
    if (key === 't') { target = document.getElementById('answer-true'); }
    else if (key === 'f') { target = document.getElementById('answer-false'); }
    else if (key === 'enter' && tag !== 'BUTTON' && tag !== 'A') { target = document.getElementById('next-button'); }

    if (target) {
        event.preventDefault();
        target.click();
    }
});

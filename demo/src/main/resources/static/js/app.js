/**
 * @file Client-side countdown timer for timed quiz assessments.
 *
 * Reads the quiz duration from `[data-duration-minutes]`, renders a live
 * `MM:SS` countdown, and automatically submits the `[data-auto-submit]` form
 * when the timer reaches zero.
 */

(() => {
  'use strict';

  /**
   * Formats total remaining seconds as a zero-padded `MM:SS` string.
   *
   * @param {number} totalSeconds - Remaining time in seconds.
   * @returns {string} Formatted countdown string.
   */
  function formatCountdown(totalSeconds) {
    const safeSeconds = Math.max(0, Math.floor(totalSeconds));
    const minutes = Math.floor(safeSeconds / 60).toString().padStart(2, '0');
    const seconds = (safeSeconds % 60).toString().padStart(2, '0');
    return `${minutes}:${seconds}`;
  }

  /**
   * Initializes the exam room countdown timer when a duration element is present.
   */
  function initExamTimer() {
    const timerEl = document.querySelector('[data-duration-minutes]');
    if (!timerEl) {
      return;
    }

    const durationMinutes = Number(timerEl.getAttribute('data-duration-minutes') || '0');
    if (!Number.isFinite(durationMinutes) || durationMinutes <= 0) {
      return;
    }

    let remainingSeconds = durationMinutes * 60;

    const tick = () => {
      timerEl.textContent = formatCountdown(remainingSeconds);

      if (remainingSeconds <= 0) {
        const examForm = document.querySelector('form[data-auto-submit]');
        if (examForm) {
          examForm.submit();
        }
        return;
      }

      remainingSeconds -= 1;
      window.setTimeout(tick, 1000);
    };

    tick();
  }

  document.addEventListener('DOMContentLoaded', initExamTimer);
})();

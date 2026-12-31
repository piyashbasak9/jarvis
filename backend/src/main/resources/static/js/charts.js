(() => {
  function renderCharts() {
    if (typeof Chart === 'undefined') return;

    document.querySelectorAll('[data-month-chart]').forEach((canvas) => {
      if (Chart.getChart(canvas)) return;
      new Chart(canvas, {
        type: 'bar',
        data: {
          labels: ['Income', 'Expenses'],
          datasets: [{
            label: 'This month',
            data: [Number(canvas.dataset.income), Number(canvas.dataset.expense)],
            backgroundColor: ['#39d5e8', '#e9a45d'],
            borderRadius: 8,
          }],
        },
        options: {
          responsive: true,
          plugins: { legend: { display: false } },
          scales: { y: { beginAtZero: true } },
        },
      });
    });
  }

  document.addEventListener('DOMContentLoaded', renderCharts);
  document.addEventListener('htmx:afterSwap', renderCharts);
})();

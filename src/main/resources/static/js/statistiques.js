const COULEURS = ["#1f3a5f", "#0f8b8d", "#e0a526", "#c4515a", "#6c5ce7", "#2f9e44", "#8d99ae", "#f08c00"];

function dessinerGraphique(id, type, libelles, valeurs, titre) {
	const canvas = document.getElementById(id);
	if (!canvas || typeof Chart === "undefined") {
		return;
	}
	new Chart(canvas, {
		type: type,
		data: {
			labels: libelles,
			datasets: [{
				label: titre,
				data: valeurs,
				backgroundColor: type === "bar" ? COULEURS[1] : COULEURS
			}]
		},
		options: {
			responsive: true,
			plugins: {
				legend: { display: type !== "bar", position: "bottom" }
			},
			scales: type === "bar" ? { y: { beginAtZero: true, ticks: { precision: 0 } } } : {}
		}
	});
}

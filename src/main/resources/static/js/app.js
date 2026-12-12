/**
 * Mikhuy Wanka - Interactividad Cliente Segura (sin código inline para cumplir CSP)
 * Autor: Angelo Jesús Quintana Rosales
 */
document.addEventListener("DOMContentLoaded", () => {
    // 1. Confirmaciones accesibles en formularios de eliminación o cancelación
    document.querySelectorAll("form[data-confirm]").forEach((form) => {
        form.addEventListener("submit", (event) => {
            const msg = form.getAttribute("data-confirm");
            if (msg && !window.confirm(msg)) {
                event.preventDefault();
            }
        });
    });

    // 2. Estimador en tiempo real de raciones solidarias al crear/editar un lote
    const inputKg = document.getElementById("cantidadKg");
    const previewRaciones = document.getElementById("previewRaciones");
    if (inputKg && previewRaciones) {
        const actualizarRaciones = () => {
            const kg = parseFloat(inputKg.value);
            if (!isNaN(kg) && kg > 0) {
                const raciones = Math.round(kg * 2.5);
                const co2 = (kg * 2.5).toFixed(1);
                previewRaciones.textContent =
                    `Impacto estimado: ${raciones} raciones solidarias y ${co2} kg de CO2 evitados.`;
            } else {
                previewRaciones.textContent = "Ingrese los kilogramos para calcular el impacto social estimado.";
            }
        };
        inputKg.addEventListener("input", actualizarRaciones);
        actualizarRaciones();
    }
});

package com.examen.ui;

import com.examen.model.Categoria;
import com.examen.model.Producto;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

import java.util.List;
import java.util.Map;

/** Gráficos: PieChart (tarta) y BarChart (barras), más 3 datos resumen. */
public class EstadisticasController {

    @FXML
    private Label lblTotal;
    @FXML
    private Label lblValor;
    @FXML
    private Label lblSinStock;
    @FXML
    private PieChart graficoCategorias;
    @FXML
    private BarChart<String, Number> graficoStock;

    @FXML
    private void initialize() {
        List<Producto> productos;
        try {
            productos = Servicios.productos().listar();
        } catch (RuntimeException e) {
            Avisos.errorDatos(e);
            return;
        }

        double valor = 0;
        int sinStock = 0;
        for (Producto p : productos) {
            valor += p.getPrecio() * p.getStock();
            if (p.getStock() == 0) {
                sinStock++;
            }
        }
        lblTotal.setText(String.valueOf(productos.size()));
        lblValor.setText(Campos.precio(valor));
        lblSinStock.setText(String.valueOf(sinStock));

        // Tarta: un PieChart.Data(nombre, valor) por porción
        for (Map.Entry<Categoria, Integer> e : Servicios.productos().contarPorCategoria().entrySet()) {
            graficoCategorias.getData().add(new PieChart.Data(e.getKey() + " (" + e.getValue() + ")", e.getValue()));
        }

        // Barras: una serie con un XYChart.Data(x, y) por barra
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Stock");
        for (Map.Entry<Categoria, Integer> e : Servicios.productos().stockPorCategoria().entrySet()) {
            serie.getData().add(new XYChart.Data<>(e.getKey().toString(), e.getValue()));
        }
        graficoStock.getData().add(serie);
    }
}

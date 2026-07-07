import java.util.Locale

// 1. MODELO DE DATOS CON NULLABILITY EXPLICÍTA
data class Medicamento(
     val nombre: String,
     val laboratorio: String?,
     val categoria: String?,
     val precio: Double,
     val cantidad: Int,
     val fechaCaducidad: String?,
     val requiereReceta: Boolean
)

// 2. REPOSITORIO DE DATOS
class InventarioRepository(private val medicamentos: List<Medicamento>) {

     fun obtenerTodos(): List<Medicamento> = medicamentos

     fun clasificarStock(cantidad: Int): String = when {
         cantidad >= 50 -> "Inventario suficiente"
         cantidad in 20..49 -> "Inventario medio"
         cantidad in 1..19 -> "Inventario bajo"
         else -> "Agotado"
     }

     fun obtenerMedicamentosEnRiesgo(): List<Medicamento> = medicamentos.filter { med ->
         med.cantidad < 20 || med.laboratorio == null || med.categoria == null || med.fechaCaducidad == null
     }

     fun calcularValorTotal(): Double = medicamentos.map { it.precio * it.cantidad }.sum()

     fun calcularPrecioPromedio(): Double = medicamentos.map { it.precio }.average()

     fun contarRequierenReceta(): Int = medicamentos.count { it.requiereReceta }

     fun agruparPorCategoria(): Map<String, List<Medicamento>> = medicamentos.groupBy {
         it.categoria ?: "Categoria no registrada"
     }

     fun totalMedicamentos(): Int = medicamentos.count()
     fun conCategoria(): Int = medicamentos.count { it.categoria != null }
     fun sinCategoria(): Int = medicamentos.count { it.categoria == null }
     fun sinLaboratorio(): Int = medicamentos.count { it.laboratorio == null }
     fun sinFechaCaducidad(): Int = medicamentos.count { it.fechaCaducidad == null }
     fun totalAgotados(): Int = medicamentos.count { it.cantidad == 0 }
     fun totalInventarioBajo(): Int = medicamentos.count { it.cantidad in 1..19 }
}

// 3. CAPA DE PRESENTACIÓN
fun main() {
     val dataset = listOf(
         Medicamento("Paracetamol 500mg", "Genfar", "Analgésicos", 2.50, 62, "2027-05-12", false),
         Medicamento("Ibuprofeno 400mg", null, "Analgésicos", 3.20, 15, "2026-11-20", false),
         Medicamento("Amoxicilina 500mg", "MK", "Antibióticos", 12.00, 45, null, true),
         Medicamento("Clonazepam 2mg", "Roche", null, 25.50, 8, "2028-01-15", true),
         Medicamento("Losartán 50mg", "Lafrancol", "Cardiología", 8.40, 0, "2025-09-30", true),
         Medicamento("Metformina 850mg", null, null, 5.10, 30, "2026-06-14", true),
         Medicamento("Omeprazol 20mg", "Bayer", "Gastrointestinal", 4.50, 55, "2027-08-22", false),
         Medicamento("Loratadina 10mg", "Genfar", "Antihistamínicos", 1.80, 18, null, false),
         Medicamento("Atorvastatina 20mg", "Pfizer", "Cardiología", 15.30, 25, "2027-03-10", true),
         Medicamento("Salbutamol Inhalador", null, "Respiratorio", 18.20, 0, "2026-12-05", true),
         Medicamento("Vitamina C 1g", "MK", "Suplementos", 6.00, 75, "2028-04-18", false),
         Medicamento("Insulina Glargina", "Sanofi", null, 42.00, 3, null, true)
     )

     val repo = InventarioRepository(dataset)

     println("==========================================================================")
     println("              SMART PHARMACY INVENTORY DASHBOARD                          ")
     println("==========================================================================\n")

     println("--- [1] LISTADO COMPLETO DE MEDICAMENTOS ---")
     repo.obtenerTodos().forEach { med ->
         val lab = med.laboratorio ?: "Laboratorio no registrado"
         val cat = med.categoria ?: "Categoria no registrada"
         val fecha = med.fechaCaducidad ?: "Fecha de caducidad pendiente"
         val estadoStock = repo.clasificarStock(med.cantidad)

         println("* ${med.nombre}")
         println("  | Lab: $lab | Cat: $cat")
         println("  | Precio: \$${String.format(Locale.US, "%.2f", med.precio)} | Stock: ${med.cantidad} u. ($estadoStock)")
         println("  | Caducidad: $fecha | Requiere Receta: ${if (med.requiereReceta) "SI" else "NO"}")
         println("-".repeat(74))
     }

     println("\n--- [2] LISTADO EXCLUSIVO DE MEDICAMENTOS EN RIESGO ---")
     repo.obtenerMedicamentosEnRiesgo().forEach { med ->
         val motivos = mutableListOf<String>()
         if (med.cantidad == 0) motivos.add("Agotado")
         if (med.cantidad in 1..19) motivos.add("Bajo Stock")
         if (med.laboratorio == null || med.categoria == null || med.fechaCaducidad == null) motivos.add("Datos Incompletos")
         
         println("[ALERTA] RIESGO: ${med.nombre.padEnd(22)} | Motivos: ${motivos.joinToString(", ")}")
     }

     println("\n--- [3] AGRUPACIÓN POR CATEGORÍA ---")
     repo.agruparPorCategoria().forEach { (categoria, lista) ->
         println("> Categoria: $categoria (${lista.size})")
         lista.forEach { med -> println("   └── ${med.nombre} (Stock: ${med.cantidad})") }
     }

     val pctRiesgo = (repo.obtenerMedicamentosEnRiesgo().size.toDouble() / repo.totalMedicamentos()) * 100

     println("\n==========================================================================")
     println("                       [4] RESUMEN EJECUTIVO FINAL                        ")
     println("==========================================================================")
     println("1. Total de medicamentos: .................................. ${repo.totalMedicamentos()}")
     println("2. Medicamentos con categoria registrada: .................. ${repo.conCategoria()}")
     println("3. Medicamentos sin categoria: ............................. ${repo.sinCategoria()}")
     println("4. Medicamentos sin laboratorio: ........................... ${repo.sinLaboratorio()}")
     println("5. Medicamentos sin fecha de caducidad: .................... ${repo.sinFechaCaducidad()}")
     println("6. Medicamentos agotados: .................................. ${repo.totalAgotados()}")
     println("7. Medicamentos con inventario bajo: ....................... ${repo.totalInventarioBajo()}")
     println("8. Precio promedio: ........................................ \$${String.format(Locale.US, "%.2f", repo.calcularPrecioPromedio())}")
     println("9. Valor total del inventario: ............................. \$${String.format(Locale.US, "%.2f", repo.calcularValorTotal())}")
     println("10. Porcentaje de medicamentos en riesgo: .................. ${String.format(Locale.US, "%.2f", pctRiesgo)}%")
     println("==========================================================================")
     println("Informacion de Control: ${repo.contarRequierenReceta()} medicamentos requieren receta.")
     println("==========================================================================")
}

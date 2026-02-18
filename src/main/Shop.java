package main;

import model.Product;
import model.Sale;
import model.Amount;
import model.Employee;
import model.Client;
import java.util.Scanner;
import java.util.ArrayList;

public class Shop {

    private Amount cash = new Amount(100);
    private ArrayList<Product> inventory;
    private int numberProducts;
    private int numberSales = 0;
    private ArrayList<Sale> sales;

    final static double TAX_RATE = 1.04;

    public Shop() {
        inventory = new ArrayList<>();
        sales = new ArrayList<>();
    }

    public static void main(String[] args) {
        Shop shop = new Shop();

        shop.loadInventory();
        shop.initSession();

        Scanner scanner = new Scanner(System.in);
        int opcion = 0;
        boolean exit = false;

        do {
            System.out.println("\n");
            System.out.println("===========================");
            System.out.println("Menu principal miTienda.com");
            System.out.println("===========================");
            System.out.println("1) Contar caja");
            System.out.println("2) A\u00f1adir producto");
            System.out.println("3) A\u00f1adir stock");
            System.out.println("4) Marcar producto proxima caducidad");
            System.out.println("5) Ver inventario");
            System.out.println("6) Venta");
            System.out.println("7) Ver ventas");
            System.out.println("8) Mostrar número total de ventas");
            System.out.println("9) Eliminar producto");
            System.out.println("10) Salir programa");
            System.out.print("Seleccione una opcion: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());

                switch (opcion) {
                    case 1:
                        shop.showCash();
                        break;

                    case 2:
                        shop.addProduct();
                        break;

                    case 3:
                        shop.addStock();
                        break;

                    case 4:
                        shop.setExpired();
                        break;

                    case 5:
                        shop.showInventory();
                        break;

                    case 6:
                        shop.sale();
                        break;

                    case 7:
                        shop.showSales();
                        break;

                    case 8:
                        shop.totalAmoutSales();
                        break;

                    case 9:
                        shop.removeProduct();
                        break;

                    case 10: //option 10: salir del programa
                        exit = true;
                        break;

                    default:
                        System.out.println("Ingrese una opción válida del menú.");
                        break;
                }
            } catch (NumberFormatException e) {
                System.out.println("Entrada no válida. Debe ingresar un número.");
            }

        } while (!exit);
    }

    /**
     * load initial inventory to shop
     */
    public void loadInventory() {
        addProduct(new Product("Manzana", 10.00, true, 10));
        addProduct(new Product("Pera", 20.00, true, 20));
        addProduct(new Product("Hamburguesa", 30.00, true, 30));
        addProduct(new Product("Fresa", 5.00, true, 20));
    }

    /**
     * show current total cash
     */
    private void showCash() {
        System.out.println("Dinero actual: " + cash);
    }

    /**
     * add a new product to inventory getting data from console
     */
    public void addProduct() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Nombre: ");
        String name = scanner.nextLine();

        if (findProduct(name) != null) {
            System.out.println("Error: el producto " + name + " ya existe");
            return;
        }
        System.out.print("Precio mayorista: ");
        double wholesalerPrice = Double.parseDouble(scanner.nextLine());
        System.out.print("Stock: ");
        int stock = Integer.parseInt(scanner.nextLine());

        addProduct(new Product(name, wholesalerPrice, true, stock));
        System.out.println("Producto añadido correctamente");
    }

    /**
     * add stock for a specific product
     */
    public void addStock() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Seleccione un nombre de producto: ");
        String name = scanner.nextLine();
        Product product = findProduct(name);

        if (product != null) {
            // ask for stock
            System.out.print("Seleccione la cantidad a a\u00f1adir: ");
            int stock = Integer.parseInt(scanner.nextLine());
            // update stock product
            product.setStock(product.getStock() + stock);
            product.setAvailable(product.getStock() > 0);
            System.out.println("El stock del producto " + name + " ha sido actualizado a " + product.getStock());

        } else {
            System.out.println("No se ha encontrado el producto con nombre " + name);
        }
    }

    /**
     * set a product as expired
     */
    private void setExpired() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Seleccione un nombre de producto: ");
        String name = scanner.nextLine();

        Product product = findProduct(name);

        if (product != null) {
            product.expire();
            System.out.println("El stock del producto " + name + " ha sido actualizado a " + product.getPublicPrice());
        } else {
            System.out.println("No se ha encontrado el producto con nombre " + name);
        }
    }

    /**
     * show all inventory
     */
    public void showInventory() {
        System.out.println("Contenido actual de la tienda:");
        for (Product product : inventory) {
            if (product != null) {
                System.out.println(product);
            }
        }
    }

    /**
     * make a sale of products to a client
     */
    public void sale() {
        // ask for client name
        Scanner sc = new Scanner(System.in);
        System.out.println("Realizar venta, escribir nombre cliente");
        String clientName = sc.nextLine();

        Client client = new Client(clientName.toUpperCase());

        // sale product until input name is not 0
        Amount totalAmount = new Amount(0);
        String name = "";
        ArrayList<Product> soldProducts = new ArrayList<>();

        while (!name.equals("0")) {
            System.out.println("Introduce el nombre del producto, escribir 0 para terminar:");
            name = sc.nextLine();

            if (name.equals("0")) {
                break;
            }
            Product product = findProduct(name);
            boolean productAvailable = false;

            if (product != null && product.isAvailable()) {
                productAvailable = true;

                totalAmount.add(product.getPublicPrice());
                soldProducts.add(product);

                product.setStock(product.getStock() - 1);
                // if no more stock, set as not available to sale
                if (product.getStock() == 0) {
                    product.setAvailable(false);
                }
                System.out.println("Producto a\u00f1adido con éxito");
            }

            if (!productAvailable) {
                System.out.println("Producto no encontrado o sin stock");
            }
        }

        // show cost total (IVA)
        totalAmount.multiply(TAX_RATE);
        cash.add(totalAmount);

        System.out.println("Venta realizada con exito, total: " + totalAmount);

        boolean paidOk = client.pay(totalAmount);
        if (!paidOk) {
            double debt = -client.getBalance().getValue();
            System.out.println("El cliente debe: " + debt + " euro");
        }

        // Guarda el numero de ventas en numberSales
        Sale sale = new Sale(client, soldProducts, totalAmount);
        sales.add(sale);
        numberSales++;
    }

    /**
     * show all sales
     */
    private void showSales() {
        System.out.println("Lista de ventas:");
        for (Sale sale : sales) {
            if (sale != null) {
                System.out.println(sale);
            }
        }
    }

    /**
     * add a product to inventory
     *
     * @param product
     */
    public void addProduct(Product product) {
        // comprobar si ya existe
        if (findProduct(product.getName()) != null) {
            System.out.println("Error: el producto " + product.getName() + " ya existe");
            return;
        }

        inventory.add(product);
        numberProducts++;
    }

    /**
     * find product by name
     *
     * @param name
     * @return product found by name
     */
    public Product findProduct(String name) {
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.get(i) != null
                    && inventory.get(i).getName().equalsIgnoreCase(name)) { //ignora si es en mayus/minus
                return inventory.get(i);
            }
        }
        return null;
    }

    private void totalAmoutSales() {
        int totalSales = 0;

        for (Sale sale : sales) {
            if (sale != null) {
                totalSales++;
            }
        }
        System.out.println("Total de todas las ventas: " + totalSales);
    }

    private void removeProduct() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Seleccione un nombre de producto: ");
        String name = sc.nextLine();

        Product product = findProduct(name);

        if (product != null) {
            inventory.remove(product);
            System.out.println("Producto eliminado correctamente");
        } else {
            System.out.println("No se ha encontrado el producto con nombre " + name);
        }
    }

    private void initSession() {
        Scanner sc = new Scanner(System.in);
        Employee employee = new Employee(Employee.EMPLOYEE_NAME, Employee.EMPLOYEE_ID, Employee.PASSWORD);

        boolean ok = false;
        while (!ok) {
            System.out.print("Introduzca numero de empleado: ");
            int user;
            try {
                user = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Entrada no válida. Debe ingresar un número.");
                continue;
            }

            System.out.print("Introduzca contraseña: ");
            String pw = sc.nextLine();

            ok = employee.login(user, pw);

            if (!ok) {
                System.out.println("Login incorrecto. Inténtalo de nuevo.");
            }
        }
    }
}

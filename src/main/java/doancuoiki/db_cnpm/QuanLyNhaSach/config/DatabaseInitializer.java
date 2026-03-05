package doancuoiki.db_cnpm.QuanLyNhaSach.config;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Account;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Permission;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Role;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.ShippingStatus;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.AccountRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.PermissionRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.RoleRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.ShippingStatusRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DatabaseInitializer implements CommandLineRunner {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final ShippingStatusRepository shippingStatusRepository;

    public DatabaseInitializer(
            PermissionRepository permissionRepository,
            RoleRepository roleRepository,
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder, ShippingStatusRepository shippingStatusRepository) {
        this.permissionRepository = permissionRepository;
        this.roleRepository = roleRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.shippingStatusRepository = shippingStatusRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println(">>> START INIT DATABASE");
        long countPermissions = this.permissionRepository.count();
        long countRoles = this.roleRepository.count();
        long countAccounts = this.accountRepository.count();
        long countShippingStatus = this.shippingStatusRepository.count();

        if (countPermissions == 0) {
            ArrayList<Permission> arr = new ArrayList<>();
            arr.add(new Permission("Create a account", "/api/v1/account", "POST", "ACCOUNTS"));
            arr.add(new Permission("Update a account", "/api/v1/account", "PUT", "ACCOUNTS"));
            arr.add(new Permission("Delete a account", "/api/v1/account/{id}", "DELETE", "ACCOUNTS"));
            arr.add(new Permission("Get a account by id", "/api/v1/account/{id}", "GET", "ACCOUNTS"));
            arr.add(new Permission("Get account with pagination", "/api/v1/accounts", "GET", "ACCOUNTS"));
            arr.add(new Permission("Change password", "/api/v1/account/change-password", "POST", "ACCOUNTS"));

            arr.add(new Permission("get categories", "/api/v1/categories", "GET", "CATEGORIES"));

            arr.add(new Permission("Create a product", "/api/v1/product", "POST", "PRODUCTS"));
            arr.add(new Permission("Update a product", "/api/v1/product/{id}", "PUT", "PRODUCTS"));
            arr.add(new Permission("Delete a product", "/api/v1/product/{id}", "DELETE", "PRODUCTS"));
            arr.add(new Permission("Get a product by id", "/api/v1/products/{id}", "GET", "PRODUCTS"));
            arr.add(new Permission("Get products with pagination", "/api/v1/products", "GET", "PRODUCTS"));
            arr.add(new Permission("Get products no pagination", "/api/v1/productsNoPagination", "GET", "PRODUCTS"));
            arr.add(new Permission("Revuene product are placed", "/api/v1/sold-products", "GET", "PRODUCTS"));
            arr.add(new Permission("Export excel product", "/api/v1/products/exportExcel", "GET", "PRODUCTS"));
            arr.add(new Permission("Import excel product", "/api/v1/products/importExcel", "POST", "PRODUCTS"));
            arr.add(new Permission("Send email top 5 product", "/api/v1/products/sendTop5NewProductsEmail", "PostMapping", "PRODUCTS"));


            arr.add(new Permission("Add item to cart", "/api/v1/cart/add", "POST", "CARTS"));
            arr.add(new Permission("Delete item from cart", "/api/v1/cart/delete/{id}", "DELETE", "CARTS"));
            arr.add(new Permission("Update cart item", "/api/v1/cart/update", "PUT", "CARTS"));
            arr.add(new Permission("Get cart by customer id", "/api/v1/cart/by-customer/{customerId}", "GET", "CARTS"));

            arr.add(new Permission("Place an order", "/api/v1/order", "POST", "ORDERS"));
            arr.add(new Permission("Fetch list order with pagination", "/api/v1/order", "GET", "ORDERS"));
            arr.add(new Permission("Get order history", "/api/v1/order/history/{id}", "GET", "ORDERS"));
            arr.add(new Permission("Create order", "/api/v1/order/create", "POST", "ORDERS"));
            arr.add(new Permission("Update order", "/api/v1/order", "PUT", "ORDERS"));
            arr.add(new Permission("Return order", "/api/v1/order/return/{id}", "POST", "ORDERS"));
            arr.add(new Permission("Print order", "/api/v1/order/downloadPdf/{id}", "POST", "ORDERS"));
            arr.add(new Permission("Get order by id", "/api/v1/order/{id}", "GET", "ORDERS"));


            arr.add(new Permission("get dashboard", "/api/v1/database/dashboard", "GET", "DASHBOARD"));
            arr.add(new Permission("Get revenue", "/api/v1/monthly-revenue", "GET", "DASHBOARD"));
            arr.add(new Permission("Get all categores and all product are placed", "/api/v1/dashboard/view1", "GET", "DASHBOARD"));
            arr.add(new Permission("Get top 5 product sold", "/api/v1/dashboard/get-top5-products-sold", "GET", "DASHBOARD"));
            arr.add(new Permission("Get view 6 dashboard", "/api/v1/dashboard/view6", "GET", "DASHBOARD"));
            arr.add(new Permission("Get Gender Ratio", "/api/v1/dashboard/view9", "GET", "DASHBOARD"));



            arr.add(new Permission("Create a customer", "/api/v1/customer", "POST", "CUSTOMERS"));
            arr.add(new Permission("Update a customer", "/api/v1/customer", "PUT", "CUSTOMERS"));
            arr.add(new Permission("Delete a customer", "/api/v1/customer/{id}", "DELETE", "CUSTOMERS"));
            arr.add(new Permission("Get a customer by id", "/api/v1/customer/{id}", "GET", "CUSTOMERS"));
            arr.add(new Permission("Get customer with pagination", "/api/v1/customers", "GET", "CUSTOMERS"));
            arr.add(new Permission("Get the top 5 customers who buy the most money", "/api/v1/top5-customers", "GET", "CUSTOMERS"));
            arr.add(new Permission("Get invoices By Customer Id", "/api/v1/customers/{customerId}/invoices", "GET", "CUSTOMERS"));


            arr.add(new Permission("Create a employee", "/api/v1/employee", "POST", "EMPLOYEES"));
            arr.add(new Permission("Update a employee", "/api/v1/employee", "PUT", "EMPLOYEES"));
            arr.add(new Permission("Delete a employee", "/api/v1/employee/{id}", "DELETE", "EMPLOYEES"));
            arr.add(new Permission("Get employee with pagination", "/api/v1/employees", "GET", "EMPLOYEES"));

            arr.add(new Permission("Get all shipping status", "/api/v1/shippingStatus", "GET", "SHIPPINGSTATUS"));


            arr.add(new Permission("Create a supplier", "/api/v1/supplier", "POST", "SUPPLIERS"));
            arr.add(new Permission("Update a supplier", "/api/v1/supplier", "PUT", "SUPPLIERS"));
            arr.add(new Permission("Delete a supplier", "/api/v1/supplier/{id}", "DELETE", "SUPPLIERS"));
            arr.add(new Permission("Get a supplier by id", "/api/v1/supplier/{id}", "GET", "SUPPLIERS"));
            arr.add(new Permission("Get suppliers no pagination", "/api/v1/suppliers", "GET", "SUPPLIERS"));
            arr.add(new Permission("Get suppliers with pagination", "/api/v1/suppliers-pagination", "GET", "SUPPLIERS"));
            arr.add(new Permission("Get product by supplier id", "/api/v1/supplier/{id}/products", "GET", "SUPPLIERS"));
            arr.add(new Permission("Get supply by supplier id", "/api/v1/supplier/{id}/supplies", "GET", "SUPPLIERS"));

            arr.add(new Permission("Create a supply", "/api/v1/supply", "POST", "SUPPLIES"));
            arr.add(new Permission("Update a supply", "/api/v1/supply", "PUT", "SUPPLIES"));
            arr.add(new Permission("Delete a supply", "/api/v1/supply/{id}", "DELETE", "SUPPLIES"));
            arr.add(new Permission("Get supplies with pagination", "/api/v1/supplies", "GET", "SUPPLIES"));
            arr.add(new Permission("Get supply by productId and supplierid", "/api/v1/fetch-supply", "POST", "SUPPLIES"));

            arr.add(new Permission("Create a import receipt", "/api/v1/receipt", "POST", "IMPORTRECEIPTS"));
            arr.add(new Permission("Update a import receipt", "/api/v1/receipt", "PUT", "IMPORTRECEIPTS"));
            arr.add(new Permission("Get import receipt with pagination", "/api/v1/receipts", "GET", "IMPORTRECEIPTS"));
            arr.add(new Permission("Complete import receipt", "/api/v1/receipt/complete/{id}", "POST", "IMPORTRECEIPTS"));
            arr.add(new Permission("Cancel import receipt", "/api/v1/receipt/cancel/{id}", "POST", "IMPORTRECEIPTS"));



            arr.add(new Permission("Upload a file", "/api/v1/files", "GET", "FILES"));


            arr.add(new Permission("Create a permission", "/api/v1/permissions", "POST", "PERMISSIONS"));
            arr.add(new Permission("Update a permission", "/api/v1/permissions", "PUT", "PERMISSIONS"));
            arr.add(new Permission("Delete a permission", "/api/v1/permissions/{id}", "DELETE", "PERMISSIONS"));
            arr.add(new Permission("Get a permission by id", "/api/v1/permissions/{id}", "GET", "PERMISSIONS"));
            arr.add(new Permission("Get permissions with pagination", "/api/v1/permissions", "GET", "PERMISSIONS"));
            arr.add(new Permission("Get permissions no pagination", "/api/v1/permissions-no-pagination", "GET", "PERMISSIONS"));
            arr.add(new Permission("Get a permission by name", "/api/v1/permissions-name", "GET", "PERMISSIONS"));


            arr.add(new Permission("Create a role", "/api/v1/role", "POST", "ROLES"));
            arr.add(new Permission("Update a role", "/api/v1/role", "PUT", "ROLES"));
            arr.add(new Permission("Delete a role", "/api/v1/role/{id}", "DELETE", "ROLES"));
            arr.add(new Permission("Get a role by id", "/api/v1/role/{id}", "GET", "ROLES"));
            arr.add(new Permission("Get roles with pagination", "/api/v1/roles", "GET", "ROLES"));
            arr.add(new Permission("Get roles no pagination", "/api/v1/role", "GET", "ROLES"));

            arr.add(new Permission("Get inventory histories with pagination", "/api/v1/inventory-histories", "GET", "INVENTORYHISTORIES"));
            arr.add(new Permission("Get stats inventory histories", "/api/v1/inventory-histories/stats", "GET", "INVENTORYHISTORIES"));

            // promoiton
            arr.add(new Permission("Create a promotion", "/api/v1/promotions", "POST", "PROMOTIONS"));
            arr.add(new Permission("Update a promotion", "/api/v1/promotions/{id}", "PUT", "PROMOTIONS"));
            arr.add(new Permission("Delete a promotion", "/api/v1/promotions/{id}", "DELETE", "PROMOTIONS"));
            arr.add(new Permission("Get a promotion by id", "/api/v1/promotions/{id}", "GET", "PROMOTIONS"));
            arr.add(new Permission("Get promotions with pagination", "/api/v1/promotions", "GET", "PROMOTIONS"));
            arr.add(new Permission("Send Top 5 New Promotions Email", "/api/v1/promotions/sendTop5NewPromotionsEmail", "POST", "PROMOTIONS"));

            // report
            arr.add(new Permission("Get report by Order", "/api/v1/reports/reportByOrder", "GET", "REPORTS"));
            arr.add(new Permission("Export report by Order to Excel", "/api/v1/reports/reportByOrder/exportExcel", "GET", "REPORTS"));
            arr.add(new Permission("Get report detail date Order", "/api/v1/reports/reportDetailDateOrder", "GET", "REPORTS"));
            arr.add(new Permission("Get statistic Order", "/api/v1/reports/statisticOrder", "GET", "REPORTS"));
            arr.add(new Permission("Get report by product", "/api/v1/reports/reportProduct", "GET", "REPORTS"));
            arr.add(new Permission("Export report by product to Excel", "/api/v1/reports/reportProduct/exportExcel", "GET", "REPORTS"));
            arr.add(new Permission("Get report product inventory", "/api/v1/reports/reportProductInventory", "GET", "REPORTS"));
            arr.add(new Permission("Export report product inventory to Excel", "/api/v1/reports/reportProductInventory/exportExcel", "GET", "REPORTS"));
            arr.add(new Permission("Get report product detail by id", "/api/v1/reports/reportProductDetail/{productId}", "GET", "REPORTS"));
            arr.add(new Permission("Export report product detail to Excel", "/api/v1/reports/reportProductDetail/{productId}/exportExcel", "GET", "REPORTS"));
            arr.add(new Permission("Get report product inventory detail by id", "/api/v1/reports/reportProductInventoryDetail/{productId}", "GET", "REPORTS"));
            arr.add(new Permission("Export report product inventory detail to Excel", "/api/v1/reports/reportProductInventoryDetail/{productId}/exportExcel", "GET", "REPORTS"));


            // notification
            arr.add(new Permission("Create a notification", "/api/v1/notifications", "POST", "NOTIFICATIONS"));
            arr.add(new Permission("Mark notification as read", "/api/v1/notifications/seen/{id}", "POST", "NOTIFICATIONS"));
            arr.add(new Permission("Mark all notifications as read", "/api/v1/notifications/seen-all", "POST", "NOTIFICATIONS"));

            // ProductType
            arr.add(new Permission("Create a product type", "/api/v1/product-types", "POST", "PRODUCTTYPE"));
            arr.add(new Permission("Update a product type", "/api/v1/product-types/{id}", "PUT", "PRODUCTTYPE"));
            arr.add(new Permission("Delete a product type", "/api/v1/product-types/{id}", "DELETE", "PRODUCTTYPE"));
            arr.add(new Permission("Get all product types", "/api/v1/product-types", "GET", "PRODUCTTYPE"));

            // Backup and Restore
            arr.add(new Permission("Backup database", "/api/v1/backup/create", "POST", "BACKUPANDRESTORE"));
            arr.add(new Permission("Backup database and send email", "/api/v1/backup/create-and-send", "POST", "BACKUPANDRESTORE"));
            arr.add(new Permission("Download file backup", "/api/v1/backup/download/{fileName}", "GET", "BACKUPANDRESTORE"));
            arr.add(new Permission("Get list file backup", "/api/v1/backup/list", "GET", "BACKUPANDRESTORE"));
            arr.add(new Permission("Restore database by fileName", "/api/v1/backup/restore/{fileName}", "POST", "BACKUPANDRESTORE"));
            arr.add(new Permission("Restore database by upload file", "/api/v1/backup/restore/upload", "POST", "BACKUPANDRESTORE"));
            arr.add(new Permission("Remove old backup", "/api/v1/backup/restore/clean", "DELETE", "BACKUPANDRESTORE"));
            arr.add(new Permission("Trigger schedule", "/api/v1/backup/trigger-scheduled", "POST", "BACKUPANDRESTORE"));


            this.permissionRepository.saveAll(arr);
        } else {
            ArrayList<Permission> arr = new ArrayList<>();
            arr.add(new Permission("Create a account", "/api/v1/account", "POST", "ACCOUNTS"));
            arr.add(new Permission("Update a account", "/api/v1/account", "PUT", "ACCOUNTS"));
            arr.add(new Permission("Delete a account", "/api/v1/account/{id}", "DELETE", "ACCOUNTS"));
            arr.add(new Permission("Get a account by id", "/api/v1/account/{id}", "GET", "ACCOUNTS"));
            arr.add(new Permission("Get account with pagination", "/api/v1/accounts", "GET", "ACCOUNTS"));
            arr.add(new Permission("Change password", "/api/v1/account/change-password", "POST", "ACCOUNTS"));

            arr.add(new Permission("get categories", "/api/v1/categories", "GET", "CATEGORIES"));

            arr.add(new Permission("Create a product", "/api/v1/product", "POST", "PRODUCTS"));
            arr.add(new Permission("Update a product", "/api/v1/product/{id}", "PUT", "PRODUCTS"));
            arr.add(new Permission("Delete a product", "/api/v1/product/{id}", "DELETE", "PRODUCTS"));
            arr.add(new Permission("Get a product by id", "/api/v1/products/{id}", "GET", "PRODUCTS"));
            arr.add(new Permission("Get products with pagination", "/api/v1/products", "GET", "PRODUCTS"));
            arr.add(new Permission("Get products no pagination", "/api/v1/productsNoPagination", "GET", "PRODUCTS"));
            arr.add(new Permission("Revuene product are placed", "/api/v1/sold-products", "GET", "PRODUCTS"));
            arr.add(new Permission("Export excel product", "/api/v1/products/exportExcel", "GET", "PRODUCTS"));
            arr.add(new Permission("Import excel product", "/api/v1/products/importExcel", "POST", "PRODUCTS"));
            arr.add(new Permission("Send email top 5 product", "/api/v1/products/sendTop5NewProductsEmail", "PostMapping", "PRODUCTS"));


            arr.add(new Permission("Add item to cart", "/api/v1/cart/add", "POST", "CARTS"));
            arr.add(new Permission("Delete item from cart", "/api/v1/cart/delete/{id}", "DELETE", "CARTS"));
            arr.add(new Permission("Update cart item", "/api/v1/cart/update", "PUT", "CARTS"));
            arr.add(new Permission("Get cart by customer id", "/api/v1/cart/by-customer/{customerId}", "GET", "CARTS"));

            arr.add(new Permission("Place an order", "/api/v1/order", "POST", "ORDERS"));
            arr.add(new Permission("Fetch list order with pagination", "/api/v1/order", "GET", "ORDERS"));
            arr.add(new Permission("Get order history", "/api/v1/order/history/{id}", "GET", "ORDERS"));
            arr.add(new Permission("Create order", "/api/v1/order/create", "POST", "ORDERS"));
            arr.add(new Permission("Update order", "/api/v1/order", "PUT", "ORDERS"));
            arr.add(new Permission("Return order", "/api/v1/order/return/{id}", "POST", "ORDERS"));
            arr.add(new Permission("Print order", "/api/v1/order/downloadPdf/{id}", "POST", "ORDERS"));
            arr.add(new Permission("Get order by id", "/api/v1/order/{id}", "GET", "ORDERS"));


            arr.add(new Permission("get dashboard", "/api/v1/database/dashboard", "GET", "DASHBOARD"));
            arr.add(new Permission("Get revenue", "/api/v1/monthly-revenue", "GET", "DASHBOARD"));
            arr.add(new Permission("Get all categores and all product are placed", "/api/v1/dashboard/view1", "GET", "DASHBOARD"));
            arr.add(new Permission("Get top 5 product sold", "/api/v1/dashboard/get-top5-products-sold", "GET", "DASHBOARD"));
            arr.add(new Permission("Get view 6 dashboard", "/api/v1/dashboard/view6", "GET", "DASHBOARD"));
            arr.add(new Permission("Get Gender Ratio", "/api/v1/dashboard/view9", "GET", "DASHBOARD"));



            arr.add(new Permission("Create a customer", "/api/v1/customer", "POST", "CUSTOMERS"));
            arr.add(new Permission("Update a customer", "/api/v1/customer", "PUT", "CUSTOMERS"));
            arr.add(new Permission("Delete a customer", "/api/v1/customer/{id}", "DELETE", "CUSTOMERS"));
            arr.add(new Permission("Get a customer by id", "/api/v1/customer/{id}", "GET", "CUSTOMERS"));
            arr.add(new Permission("Get customer with pagination", "/api/v1/customers", "GET", "CUSTOMERS"));
            arr.add(new Permission("Get the top 5 customers who buy the most money", "/api/v1/top5-customers", "GET", "CUSTOMERS"));
            arr.add(new Permission("Get invoices By Customer Id", "/api/v1/customers/{customerId}/invoices", "GET", "CUSTOMERS"));


            arr.add(new Permission("Create a employee", "/api/v1/employee", "POST", "EMPLOYEES"));
            arr.add(new Permission("Update a employee", "/api/v1/employee", "PUT", "EMPLOYEES"));
            arr.add(new Permission("Delete a employee", "/api/v1/employee/{id}", "DELETE", "EMPLOYEES"));
            arr.add(new Permission("Get employee with pagination", "/api/v1/employees", "GET", "EMPLOYEES"));

            arr.add(new Permission("Get all shipping status", "/api/v1/shippingStatus", "GET", "SHIPPINGSTATUS"));


            arr.add(new Permission("Create a supplier", "/api/v1/supplier", "POST", "SUPPLIERS"));
            arr.add(new Permission("Update a supplier", "/api/v1/supplier", "PUT", "SUPPLIERS"));
            arr.add(new Permission("Delete a supplier", "/api/v1/supplier/{id}", "DELETE", "SUPPLIERS"));
            arr.add(new Permission("Get a supplier by id", "/api/v1/supplier/{id}", "GET", "SUPPLIERS"));
            arr.add(new Permission("Get suppliers no pagination", "/api/v1/suppliers", "GET", "SUPPLIERS"));
            arr.add(new Permission("Get suppliers with pagination", "/api/v1/suppliers-pagination", "GET", "SUPPLIERS"));
            arr.add(new Permission("Get product by supplier id", "/api/v1/supplier/{id}/products", "GET", "SUPPLIERS"));
            arr.add(new Permission("Get supply by supplier id", "/api/v1/supplier/{id}/supplies", "GET", "SUPPLIERS"));

            arr.add(new Permission("Create a supply", "/api/v1/supply", "POST", "SUPPLIES"));
            arr.add(new Permission("Update a supply", "/api/v1/supply", "PUT", "SUPPLIES"));
            arr.add(new Permission("Delete a supply", "/api/v1/supply/{id}", "DELETE", "SUPPLIES"));
            arr.add(new Permission("Get supplies with pagination", "/api/v1/supplies", "GET", "SUPPLIES"));
            arr.add(new Permission("Get supply by productId and supplierid", "/api/v1/fetch-supply", "POST", "SUPPLIES"));

            arr.add(new Permission("Create a import receipt", "/api/v1/receipt", "POST", "IMPORTRECEIPTS"));
            arr.add(new Permission("Update a import receipt", "/api/v1/receipt", "PUT", "IMPORTRECEIPTS"));
            arr.add(new Permission("Get import receipt with pagination", "/api/v1/receipts", "GET", "IMPORTRECEIPTS"));
            arr.add(new Permission("Complete import receipt", "/api/v1/receipt/complete/{id}", "POST", "IMPORTRECEIPTS"));
            arr.add(new Permission("Cancel import receipt", "/api/v1/receipt/cancel/{id}", "POST", "IMPORTRECEIPTS"));



            arr.add(new Permission("Upload a file", "/api/v1/files", "GET", "FILES"));


            arr.add(new Permission("Create a permission", "/api/v1/permissions", "POST", "PERMISSIONS"));
            arr.add(new Permission("Update a permission", "/api/v1/permissions", "PUT", "PERMISSIONS"));
            arr.add(new Permission("Delete a permission", "/api/v1/permissions/{id}", "DELETE", "PERMISSIONS"));
            arr.add(new Permission("Get a permission by id", "/api/v1/permissions/{id}", "GET", "PERMISSIONS"));
            arr.add(new Permission("Get permissions with pagination", "/api/v1/permissions", "GET", "PERMISSIONS"));
            arr.add(new Permission("Get permissions no pagination", "/api/v1/permissions-no-pagination", "GET", "PERMISSIONS"));
            arr.add(new Permission("Get a permission by name", "/api/v1/permissions-name", "GET", "PERMISSIONS"));


            arr.add(new Permission("Create a role", "/api/v1/role", "POST", "ROLES"));
            arr.add(new Permission("Update a role", "/api/v1/role", "PUT", "ROLES"));
            arr.add(new Permission("Delete a role", "/api/v1/role/{id}", "DELETE", "ROLES"));
            arr.add(new Permission("Get a role by id", "/api/v1/role/{id}", "GET", "ROLES"));
            arr.add(new Permission("Get roles with pagination", "/api/v1/roles", "GET", "ROLES"));
            arr.add(new Permission("Get roles no pagination", "/api/v1/role", "GET", "ROLES"));

            arr.add(new Permission("Get inventory histories with pagination", "/api/v1/inventory-histories", "GET", "INVENTORYHISTORIES"));
            arr.add(new Permission("Get stats inventory histories", "/api/v1/inventory-histories/stats", "GET", "INVENTORYHISTORIES"));

            // promoiton
            arr.add(new Permission("Create a promotion", "/api/v1/promotions", "POST", "PROMOTIONS"));
            arr.add(new Permission("Update a promotion", "/api/v1/promotions/{id}", "PUT", "PROMOTIONS"));
            arr.add(new Permission("Delete a promotion", "/api/v1/promotions/{id}", "DELETE", "PROMOTIONS"));
            arr.add(new Permission("Get a promotion by id", "/api/v1/promotions/{id}", "GET", "PROMOTIONS"));
            arr.add(new Permission("Get promotions with pagination", "/api/v1/promotions", "GET", "PROMOTIONS"));
            arr.add(new Permission("Send Top 5 New Promotions Email", "/api/v1/promotions/sendTop5NewPromotionsEmail", "POST", "PROMOTIONS"));

            // report
            arr.add(new Permission("Get report by Order", "/api/v1/reports/reportByOrder", "GET", "REPORTS"));
            arr.add(new Permission("Export report by Order to Excel", "/api/v1/reports/reportByOrder/exportExcel", "GET", "REPORTS"));
            arr.add(new Permission("Get report detail date Order", "/api/v1/reports/reportDetailDateOrder", "GET", "REPORTS"));
            arr.add(new Permission("Get statistic Order", "/api/v1/reports/statisticOrder", "GET", "REPORTS"));
            arr.add(new Permission("Get report by product", "/api/v1/reports/reportProduct", "GET", "REPORTS"));
            arr.add(new Permission("Export report by product to Excel", "/api/v1/reports/reportProduct/exportExcel", "GET", "REPORTS"));
            arr.add(new Permission("Get report product inventory", "/api/v1/reports/reportProductInventory", "GET", "REPORTS"));
            arr.add(new Permission("Export report product inventory to Excel", "/api/v1/reports/reportProductInventory/exportExcel", "GET", "REPORTS"));
            arr.add(new Permission("Get report product detail by id", "/api/v1/reports/reportProductDetail/{productId}", "GET", "REPORTS"));
            arr.add(new Permission("Export report product detail to Excel", "/api/v1/reports/reportProductDetail/{productId}/exportExcel", "GET", "REPORTS"));
            arr.add(new Permission("Get report product inventory detail by id", "/api/v1/reports/reportProductInventoryDetail/{productId}", "GET", "REPORTS"));
            arr.add(new Permission("Export report product inventory detail to Excel", "/api/v1/reports/reportProductInventoryDetail/{productId}/exportExcel", "GET", "REPORTS"));


            // notification
            arr.add(new Permission("Create a notification", "/api/v1/notifications", "POST", "NOTIFICATIONS"));
            arr.add(new Permission("Mark notification as read", "/api/v1/notifications/seen/{id}", "POST", "NOTIFICATIONS"));
            arr.add(new Permission("Mark all notifications as read", "/api/v1/notifications/seen-all", "POST", "NOTIFICATIONS"));

            // ProductType
            arr.add(new Permission("Create a product type", "/api/v1/product-types", "POST", "PRODUCTTYPE"));
            arr.add(new Permission("Update a product type", "/api/v1/product-types/{id}", "PUT", "PRODUCTTYPE"));
            arr.add(new Permission("Delete a product type", "/api/v1/product-types/{id}", "DELETE", "PRODUCTTYPE"));
            arr.add(new Permission("Get all product types", "/api/v1/product-types", "GET", "PRODUCTTYPE"));

            // Backup and Restore
            arr.add(new Permission("Backup database", "/api/v1/backup/create", "POST", "BACKUPANDRESTORE"));
            arr.add(new Permission("Backup database and send email", "/api/v1/backup/create-and-send", "POST", "BACKUPANDRESTORE"));
            arr.add(new Permission("Download file backup", "/api/v1/backup/download/{fileName}", "GET", "BACKUPANDRESTORE"));
            arr.add(new Permission("Get list file backup", "/api/v1/backup/list", "GET", "BACKUPANDRESTORE"));
            arr.add(new Permission("Restore database by fileName", "/api/v1/backup/restore/{fileName}", "POST", "BACKUPANDRESTORE"));
            arr.add(new Permission("Restore database by upload file", "/api/v1/backup/restore/upload", "POST", "BACKUPANDRESTORE"));
            arr.add(new Permission("Remove old backup", "/api/v1/backup/restore/clean", "DELETE", "BACKUPANDRESTORE"));
            arr.add(new Permission("Trigger schedule", "/api/v1/backup/trigger-scheduled", "POST", "BACKUPANDRESTORE"));

            for (Permission perm : arr) {
                boolean exists = this.permissionRepository.existsByModuleAndApiPathAndMethod(perm.getModule(),perm.getApiPath(), perm.getMethod());
                if (!exists) {
                    this.permissionRepository.save(perm);
                    System.out.println(">>> ADDED NEW PERMISSION: " + perm.getName());
                }
            }
        }
        if (countRoles == 0) {
            List<Permission> allPermissions = this.permissionRepository.findAll();

            Role adminRole = new Role();
            adminRole.setName("ADMIN");
            adminRole.setDescription("Admin thì full permissions");
            adminRole.setPermissions(allPermissions);

            this.roleRepository.save(adminRole);

            Role userRole = new Role();
            userRole.setName("CUSTOMER");
            userRole.setDescription("Customer mặc định chỉ có thể tạo đơn hàng, xem và cập nhật thông tin cá nhân");
            List<Permission> userPermissions = new ArrayList<>();
            for (Permission p : allPermissions) {
                if (p.getModule().equals("PROMOTIONS") || p.getModule().equals("CUSTOMERS") || p.getModule().equals("ORDERS") || p.getModule().equals("ACCOUNTS") || p.getModule().equals("CARTS") || p.getModule().equals("FILES") || p.getModule().equals("PRODUCTS")) {
                    userPermissions.add(p);
                }
            }
            userRole.setPermissions(userPermissions);
            this.roleRepository.save(userRole);
        }

        if (countAccounts == 0) {
            Account adminUser = new Account();
            adminUser.setEmail("admin@gmail.com");
            adminUser.setPassword(this.passwordEncoder.encode("123456"));
            adminUser.setPhone("0123456789");
            adminUser.setUsername("Admin full quyền");
            Role adminRole = this.roleRepository.findByName("ADMIN");
            if (adminRole != null) {
                adminUser.setRole(adminRole);
            }

            Account userUser = new Account();
            userUser.setEmail("customer@gmail.com");
            userUser.setPassword(this.passwordEncoder.encode("123456"));
            userUser.setPhone("0987654321");
            userUser.setUsername("Customer mặc định");
            Role userRole = this.roleRepository.findByName("CUSTOMER");
            if (userRole != null) {
                userUser.setRole(userRole);
            }
            this.accountRepository.save(adminUser);
        }

        if(countShippingStatus == 0){
            ArrayList<ShippingStatus> arr = new ArrayList<>();
            arr.add(new ShippingStatus("Chờ xác nhận", "wait_confirm"));
            arr.add(new ShippingStatus("Đang xử lý", "processing"));
            arr.add(new ShippingStatus("Đang giao hàng", "shipping"));
            arr.add(new ShippingStatus("Đã thanh toán", "payment_completed"));
            arr.add(new ShippingStatus("Đã hủy", "canceled"));
            arr.add(new ShippingStatus("Đã hoàn trả", "returned"));
            arr.add(new ShippingStatus("Hoàn thành", "completed"));
            this.shippingStatusRepository.saveAll(arr);
        }

        if (countPermissions > 0 && countRoles > 0 && countAccounts > 0 && countShippingStatus > 0) {
            System.out.println(">>> SKIP INIT DATABASE ~ ALREADY HAVE DATA...");
        } else
            System.out.println(">>> END INIT DATABASE");
    }
}

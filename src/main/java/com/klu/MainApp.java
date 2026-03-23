package com.klu;

import org.hibernate.*;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import java.util.List;

public class MainApp {
    public static void main(String[] args) {

        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Product.class)
                .buildSessionFactory();

        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();

        // 🔷 Insert Data
        session.save(new Product(1, "Laptop", "Electronics", 50000, 10));
        session.save(new Product(2, "Phone", "Electronics", 20000, 0));
        session.save(new Product(3, "Shirt", "Clothing", 1500, 25));
        session.save(new Product(4, "Shoes", "Footwear", 3000, 5));
        session.save(new Product(5, "Watch", "Accessories", 2500, 8));
        session.save(new Product(6, "Bag", "Accessories", 1800, 12));

        tx.commit();

        // 🔷 SORT BY PRICE ASC
        System.out.println("\n--- Price ASC ---");
        Query<Product> q1 = session.createQuery("from Product p order by p.price asc", Product.class);
        q1.list().forEach(p -> System.out.println(p.getName() + " " + p.getPrice()));

        // 🔷 SORT BY PRICE DESC
        System.out.println("\n--- Price DESC ---");
        Query<Product> q2 = session.createQuery("from Product p order by p.price desc", Product.class);
        q2.list().forEach(p -> System.out.println("DESC: " + p.getName() + " " + p.getPrice()));

        // 🔷 SORT BY QUANTITY DESC
        System.out.println("\n--- Quantity DESC ---");
        Query<Product> q3 = session.createQuery("from Product p order by p.quantity desc", Product.class);
        q3.list().forEach(p -> System.out.println("QTY: " + p.getName() + " " + p.getQuantity()));

        // 🔷 PAGINATION
        System.out.println("\n--- Pagination ---");

        Query<Product> q4 = session.createQuery("from Product", Product.class);
        q4.setFirstResult(0);
        q4.setMaxResults(3);

        System.out.println("First 3:");
        q4.list().forEach(p -> System.out.println(p.getName()));

        Query<Product> q5 = session.createQuery("from Product", Product.class);
        q5.setFirstResult(3);
        q5.setMaxResults(3);

        System.out.println("Next 3:");
        q5.list().forEach(p -> System.out.println(p.getName()));

        // 🔷 AGGREGATE FUNCTIONS
        System.out.println("\n--- Aggregates ---");

        Long total = (Long) session.createQuery("select count(*) from Product").uniqueResult();
        System.out.println("Total Products: " + total);

        Long available = (Long) session.createQuery("select count(*) from Product p where p.quantity > 0").uniqueResult();
        System.out.println("Available Products: " + available);

        List<Object[]> group = session.createQuery(
                "select p.description, count(*) from Product p group by p.description").list();

        System.out.println("Grouped by Description:");
        for (Object[] row : group) {
            System.out.println(row[0] + " -> " + row[1]);
        }

        Object[] minmax = (Object[]) session.createQuery(
                "select min(p.price), max(p.price) from Product p").uniqueResult();

        System.out.println("Min Price: " + minmax[0]);
        System.out.println("Max Price: " + minmax[1]);

        // 🔷 WHERE (PRICE RANGE)
        System.out.println("\n--- Price Range (2000 - 30000) ---");

        Query<Product> q6 = session.createQuery(
                "from Product p where p.price between 2000 and 30000", Product.class);

        q6.list().forEach(p -> System.out.println("Range: " + p.getName()));

        // 🔷 LIKE QUERIES
        System.out.println("\n--- LIKE Queries ---");

        session.createQuery("from Product p where p.name like 'P%'", Product.class)
                .list().forEach(p -> System.out.println("Starts P: " + p.getName()));

        session.createQuery("from Product p where p.name like '%e'", Product.class)
                .list().forEach(p -> System.out.println("Ends e: " + p.getName()));

        session.createQuery("from Product p where p.name like '%a%'", Product.class)
                .list().forEach(p -> System.out.println("Contains a: " + p.getName()));

        session.createQuery("from Product p where length(p.name)=5", Product.class)
                .list().forEach(p -> System.out.println("Length 5: " + p.getName()));

        session.close();
        factory.close();
    }
}
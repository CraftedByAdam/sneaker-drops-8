package com.pluralsight.sneakerdrops;

import com.pluralsight.sneakerdrops.data.BrandRepository;
import com.pluralsight.sneakerdrops.data.SneakerRepository;
import com.pluralsight.sneakerdrops.models.Brand;
import com.pluralsight.sneakerdrops.models.Sneaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class StartupRunner implements CommandLineRunner {

    private final BrandRepository brandRepository;
    private final SneakerRepository sneakerRepository;

    @Autowired
    public StartupRunner(BrandRepository brandRepository, SneakerRepository sneakerRepository) {
        this.brandRepository = brandRepository;
        this.sneakerRepository = sneakerRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        seedData();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        while (running) {
            System.out.println("\n===Sneaker Drops===");
            System.out.println("1)List all shoes");
            System.out.println("2)Find by model");
            System.out.println("3)Find by price");
            System.out.println("4)Find by release year");
            System.out.println("5)Advanced Search (price + year)");
            System.out.println("6)View one sneaker by id");
            System.out.println("7)Add Sneaker");
            System.out.println("8)Update sneaker price");
            System.out.println("9)Delete sneaker");
            System.out.println("10)List sneaker by brand");
            System.out.println("0)Quit");
            System.out.print("Choose: ");
            switch (scanner.nextLine()) {
                case "1" -> listSneakers();
                case "2" -> findByModel(scanner);
                case "3" -> findByPrice(scanner);
                case "4" -> findByReleaseYear(scanner);
                case "5" -> advancedSearch(scanner);
                case "6" -> viewById(scanner);
                case "7" -> addSneaker(scanner);
                case "8" -> updateSneakerPrice(scanner);
                case "9" -> deleteSneaker(scanner);
                case "10" -> listByBrand(scanner);
                case "0" -> running = false;
                default -> System.out.println("Invalid input");
            }
        }
    }

    private void listSneakers() {
        System.out.println("---" + sneakerRepository.count() + " Sneakers---");
        for (Sneaker s : sneakerRepository.findAll()) {
            System.out.println(s.getId() + " - " + s.getModel() + "(" + s.getPrice() + ")" + " - " + s.getBrand().getName());
        }
    }

    private void findByModel(Scanner scanner) {
        System.out.print("Model: ");
        String text = scanner.nextLine();
        for (Sneaker s : sneakerRepository.findByModelContaining(text)) {
            System.out.println(s.getModel());
        }
    }

    private void findByPrice(Scanner scanner) {
        System.out.print("Price: ");
        double price = scanner.nextDouble();
        for (Sneaker s : sneakerRepository.findByPriceLessThan(price)) {
            System.out.println(" $" + s.getPrice());
        }
    }

    private void findByReleaseYear(Scanner scanner) {
        System.out.print("Year: ");
        int year = scanner.nextInt();
        scanner.nextLine();
        for (Sneaker s : sneakerRepository.findByReleaseYear(year)) {
            System.out.println(s.getReleaseYear() + " - " + s.getModel());
        }
    }

    private void advancedSearch(Scanner scanner) {
        System.out.print("Maximum price: ");
        double price = scanner.nextDouble();
        System.out.print("Minimum year: ");
        int minYear = scanner.nextInt();
        scanner.nextLine();
        for (Sneaker s : sneakerRepository.search(price, minYear)) {
            System.out.println("$" + s.getPrice() + " - " + s.getReleaseYear() + " " + s.getModel());
        }
    }

    private void viewById(Scanner scanner) {
        System.out.print("Id: ");
        Long id = scanner.nextLong();
        Sneaker sneaker = sneakerRepository.findById(id).orElse(null);
        if (sneaker == null) {
            System.out.println("Sneaker with id " + id + " not found");
        } else {
            System.out.println(sneaker.getId() + " - " + sneaker.getModel() + " - " + sneaker.getPrice());
        }
    }

    private void listBrand() {
        for (Brand b : brandRepository.findAll()) {
            System.out.println(b.getId() + " - " + b.getName());
        }
    }

    private void addSneaker(Scanner scanner) {
        System.out.print("Enter a model: ");
        String model = scanner.nextLine();
        System.out.print("Enter a price: ");
        double price = scanner.nextDouble();
        System.out.print("Enter a year: ");
        int year = scanner.nextInt();
        scanner.nextLine();

        System.out.println("Choose a brand: ");
        listBrand();
        System.out.println("Brand id: ");
        long brandId = scanner.nextLong();
        Brand brand = brandRepository.findById(brandId)
                        .orElseThrow(() -> new RuntimeException("No brand with id " + brandId));

        sneakerRepository.save(new Sneaker(model, price, year, brand));
        System.out.println("Added Sneaker.");
    }

    private void listByBrand(Scanner scanner) {
        System.out.print("Brand name: ");
        String name = scanner.nextLine();
        for (Sneaker s : sneakerRepository.findByBrand_Name(name)) {
            System.out.println(s.getModel());
        }
    }

    private void updateSneakerPrice(Scanner scanner) {
        System.out.print("Sneaker id: ");
        long id = scanner.nextInt();
        Sneaker sneaker = sneakerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No sneaker found with id " + id));
        System.out.println("New price: ");
        sneaker.setPrice(scanner.nextDouble());
        sneakerRepository.save(sneaker);
        System.out.println("Done!");
    }

    private void deleteSneaker(Scanner scanner) {
        System.out.println("Sneaker id: ");
        long id = scanner.nextLong();
        if (sneakerRepository.existsById(id)) {
            sneakerRepository.deleteById(id);
        } else {
            System.out.println("Sneaker not found.");
        }
    }

    private void seedData() {
        if (brandRepository.count() > 0) {
            return;
        }
        Brand nike = brandRepository.save(new Brand("Nike"));
        Brand adidas = brandRepository.save(new Brand("Adidas"));
        Brand newBalance = brandRepository.save(new Brand("New Balance"));
        Brand puma = brandRepository.save(new Brand("Puma"));
        Brand asics = brandRepository.save(new Brand("Asics"));

        sneakerRepository.save(new Sneaker("Moon Shoe", 105, 1972, nike));
        sneakerRepository.save(new Sneaker("Super Star", 50, 1970, adidas));
        sneakerRepository.save(new Sneaker("Track Star", 15, 1961, newBalance));
        sneakerRepository.save(new Sneaker("Atom", 55, 1950, puma));
        sneakerRepository.save(new Sneaker("Kihachiro Onitsuka", 30, 1950, asics));
    }
}

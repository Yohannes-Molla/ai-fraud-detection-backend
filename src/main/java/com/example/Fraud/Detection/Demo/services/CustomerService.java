package com.example.Fraud.Detection.Demo.services;

import com.example.Fraud.Detection.Demo.dto.Signal;
import com.example.Fraud.Detection.Demo.dto.request.CustomerRequest;
import com.example.Fraud.Detection.Demo.dto.response.CustomerResponse;
import com.example.Fraud.Detection.Demo.model.Customer;
import com.example.Fraud.Detection.Demo.model.NationalID;
import com.example.Fraud.Detection.Demo.repositories.CustomerRepository;
import com.example.Fraud.Detection.Demo.repositories.NationalIDRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@AllArgsConstructor
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final NationalIDRepository nationalIDRepository;

    public CustomerResponse createCustomer(CustomerRequest customerRequest) {
        return mapCustomerToResponse(customerRepository.save(mapCustomerRequestToCustomer(customerRequest)));
    }

    public CustomerResponse getCustomerResponse(Long id) {
        return mapCustomerToResponse(Objects.requireNonNull(customerRepository.findById(id).orElse(null)));
    }

    public Customer getCustomer(Long id) {
        return customerRepository.findById(id).orElse(null);
    }

    public Customer getCustomerByPhoneNumber(String phoneNumber) {
        Optional<Customer> optionalCustomer = customerRepository.findCustomerByPhoneNumber(phoneNumber);
        return optionalCustomer.orElse(null);
    }

    public Customer getCustomerByTIN(String tin) {
        Optional<Customer> optionalCustomer = customerRepository.findCustomerByTIN(tin);
        return optionalCustomer.orElse(null);
    }

    public Customer getCustomerByNID(String nid) {
        Optional<Customer> optionalCustomer = customerRepository.findCustomerByNID(nid);
        return optionalCustomer.orElse(null);
    }

    public Signal kycLookup(Customer customer) {
        Signal signal;

        signal = checkPhoneNumber(customer);
        if (signal != Signal.KYC_NOT_FOUND) return signal;
        signal = checkTIN(customer);
        if (signal != Signal.KYC_NOT_FOUND) return signal;
        signal = checkNID(customer);
        if (signal != Signal.KYC_NOT_FOUND) return signal;

        return Signal.KYC_NOT_FOUND;
    }

    private Signal checkPhoneNumber(Customer customer) {
        Customer customer1 = getCustomerByPhoneNumber(customer.getPhoneNumber());
        if (customer1 != null && !Objects.equals(customer1.getId(), customer.getId())) {
            return Signal.KYC_MATCH;
        }
        return Signal.KYC_NOT_FOUND;
    }

    private Signal checkTIN(Customer customer) {
        Customer customer1 = getCustomerByTIN(customer.getTIN());
        if (customer1 != null && !Objects.equals(customer1.getId(), customer.getId())) {
            return Signal.KYC_MATCH;
        }
        return Signal.KYC_NOT_FOUND;
    }

    private Signal checkNID(Customer customer) {
        Customer customer1 = getCustomerByNID(customer.getNID());
        if (customer1 != null && !Objects.equals(customer1.getId(), customer.getId())) {
            return Signal.KYC_MATCH;
        }
        return Signal.KYC_NOT_FOUND;
    }

    private CustomerResponse mapCustomerToResponse(Customer customer) {
        return CustomerResponse.builder()
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .phoneNumber(customer.getPhoneNumber())
                .NID(customer.getNID())
                .TIN(customer.getTIN())
                .build();
    }

    private Customer mapCustomerRequestToCustomer(CustomerRequest customerRequest) {
        return Customer.builder()
                .firstName(customerRequest.getFirstName())
                .lastName(customerRequest.getLastName())
                .phoneNumber(customerRequest.getPhoneNumber())
                .NID(customerRequest.getNID())
                .TIN(customerRequest.getTIN())
                .build();
    }

    public void generateCustomers() {
        List<NationalID> allNationalIDs = nationalIDRepository.findAll();

        if (allNationalIDs.size() < 80) {
            throw new RuntimeException("Not enough National IDs in database. Found " + allNationalIDs.size());
        }

        Collections.shuffle(allNationalIDs);
        Random random = new Random();
        List<Customer> customers = new ArrayList<>();

        // Generate 80 customers with existing NIDs
        for (int i = 0; i < 80; i++) {
            NationalID nid = allNationalIDs.get(i);
            customers.add(createRandomCustomer(nid.getNationalID(), random));
        }

        // Generate 20 customers with no NID
        for (int i = 0; i < 20; i++) {
            customers.add(createRandomCustomer(null, random));
        }

        customerRepository.saveAll(customers);
        System.out.println("✅ Successfully generated and saved 100 customers (80 with NIDs, 20 without).");
    }

    private Customer createRandomCustomer(String nid, Random random) {
        String[] firstNames = {"John", "Jane", "Alex", "Liya", "Samuel", "Hana", "Dawit", "Sara", "Mikael", "Betty"};
        String[] lastNames = {"Molla", "Kebede", "Teshome", "Alemu", "Tesfaye", "Abebe", "Yohannes", "Bekele"};

        String firstName = firstNames[random.nextInt(firstNames.length)];
        String lastName = lastNames[random.nextInt(lastNames.length)];
        String phone = "+2519" + (10000000 + random.nextInt(89999999));
        String tin = String.format("%010d", random.nextInt(1_000_000_000));

        return Customer.builder()
                .firstName(firstName)
                .lastName(lastName)
                .phoneNumber(phone)
                .TIN(tin)
                .NID(nid)
                .build();
    }
}

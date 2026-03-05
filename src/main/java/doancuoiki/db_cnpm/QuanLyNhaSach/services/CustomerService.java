package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Account;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Customer;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Role;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ViewDB.TopCustomerDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ViewDB.View7DTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ViewDB.View9DTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqUpdateAccountDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.mapper.CustomerMapper;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.AccountRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.CustomerRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerService(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    public boolean checkEmailExist(String email) {
        return customerRepository.existsByEmail(email);
    }

    public Customer createCustomer(Customer rqCustomer) {
        return customerRepository.save(rqCustomer);
    }

    public boolean checkCustomerExist(Long id) {
        return customerRepository.existsById(id);
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id).orElse(null);
    }

    public Customer getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }

    //
    // public List<Account> getAllAccount() {
    // return accountRepository.findAll();
    // }
    //
    public ResultPaginationDTO getAllCustomerWithPagination(Specification<Customer> spec, Pageable pageable) {
        Page<Customer> pageCustomers = this.customerRepository.findAll(spec, pageable);
        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();
        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());
        meta.setPages(pageCustomers.getTotalPages());
        meta.setTotal(pageCustomers.getTotalElements());
        rs.setMeta(meta);
        List<ResCustomerDTO> res = customerMapper.toDtoList(pageCustomers.getContent());
        rs.setResult(res);
        return rs;
    }

    //
    public ResCustomerDTO updateCustomer(Customer rqCustomer) throws AppException {
        Customer customerDB = customerRepository.findById(rqCustomer.getId()).orElse(null);
        if (customerDB == null) {
            throw new AppException("Account not found");
        }
        boolean checkEmail = customerRepository.existsByEmail(rqCustomer.getEmail());
        if (checkEmail && !customerDB.getEmail().equals(rqCustomer.getEmail())) {
            throw new AppException("Email đã tồn tại");
        }
        customerDB.setName(rqCustomer.getName());
        customerDB.setPhone(rqCustomer.getPhone());
        customerDB.setAddress(rqCustomer.getAddress());
        if(StringUtils.isNoneBlank(rqCustomer.getEmail())) {
            customerDB.setEmail(rqCustomer.getEmail());
        }
        customerDB.setBirthday(rqCustomer.getBirthday());
        customerDB.setGender(rqCustomer.getGender());
        return customerMapper.toDto(customerRepository.save(customerDB));
    }

    //
    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }


    public long countCustomer() {
        return customerRepository.count();
    }

    public List<View9DTO> getView9() {
        List<Customer> customers = customerRepository.findAll();
        List<View9DTO> view9DTOS = new ArrayList<>();
        int genderMale = 0;
        int genderFemale = 0;
        int genderOther = 0;
        for (Customer customer : customers) {
            if(customer.getGender() == null) {
                genderOther++;
                continue;
            }
            if (customer.getGender().equals("Nam")) {
                genderMale++;
            } else if (customer.getGender().equals("Nữ")) {
                genderFemale++;
            } else {
                genderOther++;
            }
        }
        view9DTOS.add(new View9DTO("Nam", genderMale, genderMale / (double) customers.size() * 100));
        view9DTOS.add(new View9DTO("Nữ", genderFemale, genderFemale / (double) customers.size() * 100));
        view9DTOS.add(new View9DTO("Khác", genderOther, genderOther / (double) customers.size() * 100));
        return view9DTOS;
    }

}

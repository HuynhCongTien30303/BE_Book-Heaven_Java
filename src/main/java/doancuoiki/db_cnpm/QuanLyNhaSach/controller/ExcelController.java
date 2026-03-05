package doancuoiki.db_cnpm.QuanLyNhaSach.controller;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Account;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.AccountRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.excel.BaseExport;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/v1/excel")
public class ExcelController {

    private final AccountRepository accountRepository;

    public ExcelController(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @GetMapping("/export")
    public void exportToExcel(HttpServletResponse response) throws IOException, NoSuchFieldException {
        response.setContentType("application/octet-stream");
        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
        String currentDateTime = dateFormatter.format(new Date());
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=users_" + currentDateTime + ".xlsx";
        response.setHeader(headerKey, headerValue);

        List<Account> listUsers = accountRepository.findAll();

        new BaseExport<>(listUsers)
                .writeHeaderLine(new String[]{"id", "username", "email"})
                .writeDataLines(new String[]{"id", "username", "email"}, Account.class)
                .export(response);
    }
}

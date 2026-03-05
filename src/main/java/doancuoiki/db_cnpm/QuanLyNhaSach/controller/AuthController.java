package doancuoiki.db_cnpm.QuanLyNhaSach.controller;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Customer;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Role;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResAccountDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.AccountRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.CustomerRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Account;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ApiResponse;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResCreateAccountDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResLoginDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.SecurityUtil;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import jakarta.validation.Valid;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@RestController
@RequestMapping("/api/v1")
public class AuthController {

        private final AuthenticationManagerBuilder authenticationManagerBuilder;
        private final SecurityUtil securityUtil;
        private final AccountService accountService;
        private final PasswordEncoder passwordEncoder;
        private final RoleService roleService;
        private final CustomerService customerService;
        private final AuthenticationService authenticationService;
        private final AccountRepository accountRepository;
        private final EmailService emailService;
        private final CustomerRepository customerRepository;

        @Value("${nqoctai.jwt.refresh-token-validity-in-seconds}")
        private long refreshTokenExpiration;

        private static final SecureRandom random = new SecureRandom();


        public AuthController(AuthenticationManagerBuilder authenticationManagerBuilder, SecurityUtil securityUtil,
                              AccountService accountService, PasswordEncoder passwordEncoder, RoleService roleService, CustomerService customerService, AuthenticationService authenticationService, AccountRepository accountRepository, EmailService emailService, CustomerRepository customerRepository) {
                this.authenticationManagerBuilder = authenticationManagerBuilder;
                this.securityUtil = securityUtil;
                this.accountService = accountService;
                this.passwordEncoder = passwordEncoder;
                this.roleService = roleService;
                this.customerService = customerService;
                this.authenticationService = authenticationService;
                this.accountRepository = accountRepository;
                this.emailService = emailService;
                this.customerRepository = customerRepository;
        }

        @PostMapping("/auth/login")
        public ResponseEntity<ApiResponse<ResLoginDTO>> login(@Valid @RequestBody ReqLoginDTO reqLoginDTO) {
                UsernamePasswordAuthenticationToken loginToken = new UsernamePasswordAuthenticationToken(
                                reqLoginDTO.getUsername(), reqLoginDTO.getPassword());
                Authentication authentication = authenticationManagerBuilder.getObject().authenticate(loginToken);
                SecurityContextHolder.getContext().setAuthentication(authentication);

                ResLoginDTO resLoginDTO = new ResLoginDTO();
                Account currentAccountDB = accountService.getUserByEmail(reqLoginDTO.getUsername());

                if (currentAccountDB != null) {
                        ResLoginDTO.AccountLogin accountLogin = new ResLoginDTO.AccountLogin(currentAccountDB.getId(),
                                        currentAccountDB.getEmail(),
                                        currentAccountDB.getUsername(),
                                        currentAccountDB.getAvatar(),
                                        currentAccountDB.getPhone(),
                                        currentAccountDB.getRole().getName(),
                                        currentAccountDB.getCustomer(),
                                        currentAccountDB.getEmployee()
                        );
                        resLoginDTO.setAccount(accountLogin);
                }
                String access_token = this.securityUtil.createAccessToken(authentication.getName(), resLoginDTO);

                resLoginDTO.setAccessToken(access_token);

                String refresh_token = this.securityUtil.createRefreshToken(reqLoginDTO.getUsername(), resLoginDTO);
                ResponseCookie resCookies = ResponseCookie
                                .from("refresh_token", refresh_token)
                                .httpOnly(true)
                                .secure(true)
                                .path("/")
                                .maxAge(refreshTokenExpiration)
                                .build();

                ApiResponse<ResLoginDTO> response = new ApiResponse<ResLoginDTO>();
                response.setData(resLoginDTO);
                response.setMessage("Đăng nhập thành công");
                response.setStatus(HttpStatus.OK.value());

                return ResponseEntity.ok()
                                .header(HttpHeaders.SET_COOKIE, resCookies.toString())
                                .body(response);
        }

        @GetMapping("/auth/account")
        public ResponseEntity<ApiResponse<ResLoginDTO.UserGetAccount>> getAccount() {
                String email = SecurityUtil.getCurrentUserLogin().isPresent() ? SecurityUtil.getCurrentUserLogin().get()
                                : "";

                Account currentAccountDB = accountService.getUserByEmail(email);
                ResLoginDTO.AccountLogin accountLogin = new ResLoginDTO.AccountLogin();
                ResLoginDTO.UserGetAccount userGetAccount = new ResLoginDTO.UserGetAccount();

                if (currentAccountDB != null) {
                        accountLogin.setId(currentAccountDB.getId());
                        accountLogin.setEmail(currentAccountDB.getEmail());
                        accountLogin.setName(currentAccountDB.getUsername());
                        accountLogin.setAvatar(currentAccountDB.getAvatar());
                        accountLogin.setPhone(currentAccountDB.getPhone());
                        if(currentAccountDB.getCustomer() != null){
                                accountLogin.setCustomer(currentAccountDB.getCustomer());
                        }
                        if(currentAccountDB.getEmployee() != null){
                                accountLogin.setEmployee(currentAccountDB.getEmployee());
                        }
                        accountLogin.setRole(currentAccountDB.getRole().getName());
                        userGetAccount.setAccount(accountLogin);
                }

                ApiResponse<ResLoginDTO.UserGetAccount> response = new ApiResponse<ResLoginDTO.UserGetAccount>();
                response.setData(userGetAccount);
                response.setMessage("Lấy thông tin tài khoản thành công");
                response.setStatus(HttpStatus.OK.value());
                return ResponseEntity.ok().body(response);

        }

        @GetMapping("/auth/refresh")
        public ResponseEntity<ApiResponse<ResLoginDTO>> getRefreshToken(
                        @CookieValue(name = "refresh_token", defaultValue = "abc") String refresh_token)
                        throws AppException {
                if (refresh_token.equals("abc")) {
                        throw new AppException("Bạn không có refresh token ở cookie");
                }

                // check valid
                Jwt decodedToken = this.securityUtil.checkValidRefreshToken(refresh_token);
                String email = decodedToken.getSubject();

                // get current account
                Account currentAccountDB = accountService.getUserByEmail(email);
                ResLoginDTO resLoginDTO = new ResLoginDTO();
                ResLoginDTO.AccountLogin accountLogin = new ResLoginDTO.AccountLogin(currentAccountDB.getId(),
                                currentAccountDB.getEmail(),
                                currentAccountDB.getUsername(),
                                currentAccountDB.getAvatar(),
                                currentAccountDB.getPhone(),
                                currentAccountDB.getRole().getName(),
                                currentAccountDB.getCustomer(),
                                currentAccountDB.getEmployee()
                                );
                resLoginDTO.setAccount(accountLogin);
                String access_token = this.securityUtil.createAccessToken(email, resLoginDTO);
                resLoginDTO.setAccessToken(access_token);

                // create new refresh token
                String new_refresh_token = this.securityUtil.createRefreshToken(email, resLoginDTO);

                // set new refresh token to cookie
                ResponseCookie resCookies = ResponseCookie
                                .from("refresh_token", new_refresh_token)
                                .httpOnly(true)
                                .secure(true)
                                .path("/")
                                .maxAge(refreshTokenExpiration)
                                .build();

                ApiResponse<ResLoginDTO> response = new ApiResponse<ResLoginDTO>();
                response.setData(resLoginDTO);
                response.setMessage("Refresh token thành công");
                response.setStatus(HttpStatus.OK.value());
                return ResponseEntity.ok()
                                .header(HttpHeaders.SET_COOKIE, resCookies.toString())
                                .body(response);

        }

        @PostMapping("/auth/logout")
        public ResponseEntity<ApiResponse<Void>> logout() throws AppException {
                String email = SecurityUtil.getCurrentUserLogin().isPresent() ? SecurityUtil.getCurrentUserLogin().get()
                                : "";
                if (email.equals("")) {
                        throw new AppException("Access token không hợp lệ");
                }
                ResponseCookie deleteSpringCookie = ResponseCookie
                                .from("refresh_token", null)
                                .httpOnly(true)
                                .secure(true)
                                .path("/")
                                .maxAge(0)
                                .build();

                ApiResponse<Void> response = new ApiResponse<>();
                response.setMessage("Đăng xuất thành công");
                response.setStatus(HttpStatus.OK.value());
                return ResponseEntity.ok()
                                .header(HttpHeaders.SET_COOKIE, deleteSpringCookie.toString())
                                .body(response);
        }

        @PostMapping("/auth/register")
        @Transactional(rollbackFor =  Exception.class)
        public ResponseEntity<ApiResponse<ResCreateAccountDTO>> register(@Valid @RequestBody ReqRegister rqRegister)
                        throws AppException {
                boolean isEmailExist = this.accountService.isExistUserByEmail(rqRegister.getEmail());
                if (isEmailExist) {
                        throw new AppException(
                                        "Email " + rqRegister.getEmail() + "đã tồn tại, vui lòng sử dụng email khác.");
                }

                boolean isPhoneExist = this.accountService.isExistUserByPhone(rqRegister.getPhone());
                if (isPhoneExist) {
                        throw new AppException(
                                        "Số điện thoại " + rqRegister.getPhone() + " đã tồn tại, vui lòng sử dụng số điện thoại khác.");
                }

                String hashPassword = this.passwordEncoder.encode(rqRegister.getPassword());
                Account account = new Account();
                account.setEmail(rqRegister.getEmail());
                account.setUsername(rqRegister.getUsername());
                account.setPhone(rqRegister.getPhone());
                account.setPassword(hashPassword);
                Role role = roleService.getRoleByName("CUSTOMER");
                if(role == null){
                        throw new AppException("Role không tồn tại");
                }
                account.setRole(role);

                Customer customer = new  Customer();
                boolean isCustomerExist = customerRepository.existsByEmail(rqRegister.getEmail());
                if (isCustomerExist) {
                        customer = customerRepository.findByEmail(rqRegister.getEmail());
                } else {
                        customer.setEmail(rqRegister.getEmail());
                        customer.setName(rqRegister.getUsername());
                        customer.setPhone(rqRegister.getPhone());
                        customer = this.customerService.createCustomer(customer);
                }
                account.setCustomer(customer);
                account = this.accountService.createAccount(account);

                ResCreateAccountDTO resCreateAccountDTO = new ResCreateAccountDTO();
                resCreateAccountDTO.setEmail(account.getEmail());
                resCreateAccountDTO.setUsername(account.getUsername());

                ApiResponse<ResCreateAccountDTO> response = new ApiResponse<>();
                response.setData(resCreateAccountDTO);
                response.setMessage("Tạo tài khoản thành công");
                response.setStatus(HttpStatus.CREATED.value());

                return ResponseEntity.status(HttpStatus.CREATED)
                                .body(response);
        }

        @PostMapping("/auth/outbound/authentication")
        public ResponseEntity<ApiResponse<ResLoginDTO>> loginOutbound(@RequestParam("code") String code) throws AppException {
                ResLoginDTO resLoginDTO = authenticationService.outboundAuthenticate(code);
                ApiResponse<ResLoginDTO> response = new ApiResponse<ResLoginDTO>();
                response.setData(resLoginDTO);
                response.setMessage("Đăng nhập thành công");
                response.setStatus(HttpStatus.OK.value());
                String refreshToken = this.securityUtil.createRefreshToken(resLoginDTO.getAccount().getEmail(), resLoginDTO);

                ResponseCookie resCookies = ResponseCookie
                        .from("refresh_token", refreshToken)
                        .httpOnly(true)
                        .secure(true)
                        .path("/")
                        .maxAge(refreshTokenExpiration)
                        .build();

                return ResponseEntity.ok()
                        .header(HttpHeaders.SET_COOKIE, resCookies.toString())
                        .body(response);
        }
        @PostMapping("/auth/loginWithGoogle")
        public ResponseEntity<ApiResponse<ResLoginDTO>> loginWithGoogle(@RequestBody ReqLoginGoogleDTO req) throws AppException {
                String idToken = req.getIdToken();

                FirebaseToken decodedToken;
                try {
                        decodedToken = FirebaseAuth.getInstance().verifyIdToken(idToken);
                } catch (Exception e) {
                        throw new AppException("ID Token Google không hợp lệ");
                }

                String email = decodedToken.getEmail();
                String name = decodedToken.getName();
                var account = accountRepository.findByEmail(email);
                ResLoginDTO resLogin = new ResLoginDTO();
                if (account != null) {
                        ResLoginDTO.AccountLogin accountLogin = new ResLoginDTO.AccountLogin(account.getId(),
                                account.getEmail(),
                                account.getUsername(),
                                account.getAvatar(),
                                account.getPhone(),
                                account.getRole().getName(),
                                account.getCustomer(),
                                account.getEmployee());
                        resLogin.setAccount(accountLogin);
                        String accessToken = securityUtil.createAccessToken(email, resLogin);
                        resLogin.setAccessToken(accessToken);
                } else {
                        Customer customer = new  Customer();
                        customer.setEmail(email);
                        customer.setName(name);
                        customer = this.customerService.createCustomer(customer);
                        Account newAccount = new Account();
                        newAccount.setEmail(email);
                        newAccount.setUsername(name);
                        newAccount.setPassword("oauth2loginwithgoogle");
                        Role role = roleService.getRoleByName("CUSTOMER");
                        if(role == null) {
                                throw new AppException("Role không tồn tại");
                        }
                        newAccount.setRole(role);
                        newAccount.setCustomer(customer);
                        newAccount = this.accountRepository.save(newAccount);
                        ResLoginDTO.AccountLogin accountLogin = new ResLoginDTO.AccountLogin(newAccount.getId(),
                                newAccount.getEmail(),
                                newAccount.getUsername(),
                                newAccount.getAvatar(),
                                newAccount.getPhone(),
                                newAccount.getRole().getName(),
                                newAccount.getCustomer(),
                                newAccount.getEmployee());
                        resLogin.setAccount(accountLogin);
                        String accessToken = securityUtil.createAccessToken(email, resLogin);
                        resLogin.setAccessToken(accessToken);
                }
                ApiResponse<ResLoginDTO> response = new ApiResponse<>();
                response.setData(resLogin);
                response.setMessage("Đăng nhập thành công");
                response.setStatus(HttpStatus.OK.value());
                String refreshToken = this.securityUtil.createRefreshToken(resLogin.getAccount().getEmail(), resLogin);
                ResponseCookie resCookies = ResponseCookie
                        .from("refresh_token", refreshToken)
                        .httpOnly(true)
                        .secure(true)
                        .path("/")
                        .maxAge(refreshTokenExpiration)
                        .build();
                return ResponseEntity.ok()
                        .header(HttpHeaders.SET_COOKIE, resCookies.toString())
                        .body(response);
        }

        @PostMapping("/auth/retry-password")
        public ResponseEntity<ApiResponse<Void>> retryPassword(@RequestParam("email") String email) throws AppException {
                Account account = this.accountService.getUserByEmail(email);
                if(account == null){
                        throw new AppException("Tài khoản không tồn tài");
                }
                String otp = generateOtp();
                account.setCodeId(otp);
                Instant codeExpired = Instant.now().plus(5, ChronoUnit.MINUTES);
                account.setCodeExpired(codeExpired);
                this.accountRepository.save(account);

                emailService.sendEmailFromTemplateSync(
                        account.getEmail(),
                        "The book heaven - Retry Password",
                        "mail/forget-password",
                        account.getUsername(),
                        otp);

                ApiResponse<Void> response = new ApiResponse<>();
                response.setMessage("Gửi mã xác nhận thành công. Vui lòng kiểm tra email");
                response.setStatus(HttpStatus.OK.value());
                return ResponseEntity.ok(response);
        }

        @PostMapping("/auth/change-password-retry")
        public ResponseEntity<ApiResponse<Void>> changePasswordRetry(@RequestBody ReqChangePasswordRetryDTO req) throws AppException {
                Account user = this.accountService.getUserByEmail(req.getEmail());
                if (user == null) {
                        throw new AppException("User not found");
                }
                if (user.getCodeExpired().isBefore(Instant.now())) {
                        throw new AppException("Code expired");
                }
                if (!user.getCodeId().equals(req.getCode())) {
                        throw new AppException("Code not match");
                }
                String hashPassword = passwordEncoder.encode(req.getPassword());
                user.setPassword(hashPassword);
                this.accountRepository.save(user);
                ApiResponse<Void> response = new ApiResponse<>();
                response.setMessage("Đổi mật khẩu thành công");
                response.setStatus(HttpStatus.OK.value());
                return ResponseEntity.ok(response);
        }

        @PostMapping("/auth/resend-code")
        public ResponseEntity<ApiResponse<Void>> resendCode(@RequestParam String email) throws AppException {
                Account user = this.accountService.getUserByEmail(email);
                if (user == null) {
                        throw new AppException("User not found");
                }
                String otp = generateOtp();
                user.setCodeId(otp);
                Instant codeExpired = Instant.now().plus(5, ChronoUnit.MINUTES);
                user.setCodeExpired(codeExpired);
                this.accountRepository.save(user);

                this.emailService.sendEmailFromTemplateSync(
                        user.getEmail(),
                        "The book heaven - Resend Code",
                        "mail/forget-password",
                        user.getUsername(),
                        otp);

                ApiResponse<Void> response = new ApiResponse<>();
                response.setMessage("Gửi mã xác nhận thành công. Vui lòng kiểm tra email");
                response.setStatus(HttpStatus.OK.value());


                return ResponseEntity.ok(response);
        }

        public static String generateOtp() {
                int otp = 100000 + random.nextInt(900000); // đảm bảo luôn có 6 chữ số
                return String.valueOf(otp);
        }


}

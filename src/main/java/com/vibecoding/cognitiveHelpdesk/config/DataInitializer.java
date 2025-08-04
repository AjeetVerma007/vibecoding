package com.vibecoding.cognitiveHelpdesk.config;

import com.vibecoding.cognitiveHelpdesk.entity.*;
import com.vibecoding.cognitiveHelpdesk.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;
    
    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private TicketMessageRepository ticketMessageRepository;

    @Override
    public void run(String... args) throws Exception {
        // Only initialize if database is empty
        if (userRepository.count() == 0) {
            initializeUsers();
            initializeCategories();
            initializeKnowledgeBase();
            initializeSampleTickets();
        }
    }

    private void initializeUsers() {
        List<User> users = Arrays.asList(
            new User("John Doe", "john.doe@company.com", "IT", User.UserRole.EMPLOYEE),
            new User("Jane Smith", "jane.smith@company.com", "HR", User.UserRole.EMPLOYEE),
            new User("Mike Johnson", "mike.johnson@company.com", "Finance", User.UserRole.EMPLOYEE),
            new User("Sarah Wilson", "sarah.wilson@company.com", "Marketing", User.UserRole.EMPLOYEE),
            new User("Alex Thompson", "alex.thompson@company.com", "IT", User.UserRole.SUPPORT_AGENT),
            new User("Lisa Brown", "lisa.brown@company.com", "IT", User.UserRole.SUPPORT_AGENT),
            new User("Admin User", "admin@company.com", "IT", User.UserRole.ADMIN)
        );
        
        userRepository.saveAll(users);
        System.out.println("Initialized " + users.size() + " users");
    }

    private void initializeCategories() {
        List<Category> categories = Arrays.asList(
            new Category("Hardware", "Computer hardware and equipment issues", "#dc3545"),
            new Category("Software", "Software applications and system issues", "#007bff"),
            new Category("Network", "Internet, WiFi, and network connectivity", "#28a745"),
            new Category("Account", "User accounts, passwords, and permissions", "#ffc107"),
            new Category("General", "General support and miscellaneous issues", "#6c757d")
        );
        
        categoryRepository.saveAll(categories);
        System.out.println("Initialized " + categories.size() + " categories");
    }

    private void initializeKnowledgeBase() {
        List<Category> categories = categoryRepository.findAll();
        Category hardware = categories.stream().filter(c -> c.getName().equals("Hardware")).findFirst().orElse(null);
        Category software = categories.stream().filter(c -> c.getName().equals("Software")).findFirst().orElse(null);
        Category network = categories.stream().filter(c -> c.getName().equals("Network")).findFirst().orElse(null);
        Category account = categories.stream().filter(c -> c.getName().equals("Account")).findFirst().orElse(null);
        Category general = categories.stream().filter(c -> c.getName().equals("General")).findFirst().orElse(null);

        List<KnowledgeBase> knowledgeEntries = Arrays.asList(
            // Hardware Issues
            new KnowledgeBase("Computer Won't Start", 
                "My computer won't turn on or start up", 
                "Try these steps: 1. Check power cable connections 2. Press and hold power button for 10 seconds 3. Try a different power outlet 4. Check if power LED is on 5. If still not working, contact IT support for hardware diagnosis.",
                hardware),
                
            new KnowledgeBase("Monitor Not Working",
                "My monitor screen is black or not displaying anything",
                "To fix monitor issues: 1. Check monitor power cable 2. Verify video cable (HDMI/VGA) connection 3. Try different video cable if available 4. Check monitor input source settings 5. Test with different computer if possible 6. If none work, monitor may need replacement.",
                hardware),
                
            new KnowledgeBase("Printer Not Printing",
                "Printer is not printing documents or showing errors",
                "Printer troubleshooting steps: 1. Check printer power and connection 2. Verify paper tray has paper 3. Check ink/toner levels 4. Clear any paper jams 5. Restart printer and computer 6. Reinstall printer drivers if needed 7. Run printer diagnostic test.",
                hardware),

            // Software Issues
            new KnowledgeBase("Application Crashes",
                "My application keeps crashing or freezing",
                "To resolve application crashes: 1. Close and restart the application 2. Restart your computer 3. Check for software updates 4. Run the application as administrator 5. Clear application cache/temporary files 6. Reinstall the application if problem persists 7. Check system requirements.",
                software),
                
            new KnowledgeBase("Software Installation Failed",
                "I can't install new software or getting installation errors",
                "Software installation troubleshooting: 1. Run installer as administrator 2. Disable antivirus temporarily 3. Check system requirements 4. Clear Windows temp files 5. Download fresh installer file 6. Check available disk space 7. Contact IT if admin rights needed.",
                software),
                
            new KnowledgeBase("System Running Slow",
                "My computer is running very slowly",
                "To improve system performance: 1. Restart your computer 2. Close unnecessary programs 3. Run disk cleanup 4. Check for malware/virus 5. Update system and drivers 6. Check available storage space 7. Disable startup programs 8. Consider memory upgrade if persistently slow.",
                software),

            // Network Issues
            new KnowledgeBase("WiFi Connection Problems",
                "I can't connect to WiFi or internet is not working",
                "WiFi troubleshooting steps: 1. Check WiFi is enabled 2. Restart WiFi adapter 3. Forget and reconnect to network 4. Restart router/modem 5. Update network drivers 6. Run network troubleshooter 7. Check with IT for network issues 8. Try ethernet cable as backup.",
                network),
                
            new KnowledgeBase("VPN Connection Issues",
                "VPN is not connecting or keeps disconnecting",
                "VPN troubleshooting: 1. Check internet connection first 2. Restart VPN client 3. Try different VPN server 4. Check VPN credentials 5. Disable other VPN software 6. Update VPN client 7. Check firewall settings 8. Contact IT for VPN configuration help.",
                network),
                
            new KnowledgeBase("Email Not Working",
                "Email is not sending/receiving or showing sync errors",
                "Email troubleshooting: 1. Check internet connection 2. Restart email client 3. Check email account settings 4. Update email client 5. Check server status 6. Clear email cache 7. Reconfigure email account 8. Check with IT for server settings.",
                network),

            // Account Issues
            new KnowledgeBase("Password Reset",
                "I forgot my password and need to reset it",
                "Password reset process: 1. Use 'Forgot Password' link on login page 2. Check email for reset instructions 3. Follow reset link and create new password 4. Use company password policy guidelines 5. If no email received, check spam folder 6. Contact IT support if reset link doesn't work.",
                account),
                
            new KnowledgeBase("Account Locked",
                "My account is locked and I can't log in",
                "Account unlock steps: 1. Wait 15 minutes for automatic unlock 2. Contact IT support for immediate unlock 3. Verify correct username/password 4. Check if account is disabled 5. Reset password if needed 6. Review security policies to prevent future lockouts.",
                account),
                
            new KnowledgeBase("Access Permissions",
                "I don't have permission to access files or applications",
                "Permission issues resolution: 1. Verify you need access for job duties 2. Contact your manager for approval 3. Submit access request to IT 4. Provide business justification 5. Wait for approval and processing 6. Contact IT if access still not working after approval.",
                account),

            // General Issues
            new KnowledgeBase("How to Submit IT Ticket",
                "How do I submit a support ticket for IT issues",
                "To submit an IT support ticket: 1. Use this helpdesk system 2. Select appropriate category 3. Provide detailed description 4. Include screenshots if helpful 5. Specify urgency level 6. Our AI will try to help immediately 7. Human agent will follow up if needed.",
                general),
                
            new KnowledgeBase("Emergency IT Support",
                "I have an urgent IT issue that needs immediate attention",
                "For emergency IT support: 1. Call IT hotline: 555-0123 2. Mark ticket as 'URGENT' priority 3. Include 'EMERGENCY' in ticket title 4. Explain business impact 5. Provide contact number 6. Stay available for immediate response 7. Use backup systems if available.",
                general)
        );

        for (KnowledgeBase kb : knowledgeEntries) {
            kb.setKeywords(extractKeywords(kb.getQuestion() + " " + kb.getAnswer()));
            kb.setConfidence(95);
            kb.setCreatedBy("System Administrator");
        }

        knowledgeBaseRepository.saveAll(knowledgeEntries);
        System.out.println("Initialized " + knowledgeEntries.size() + " knowledge base entries");
    }

    private void initializeSampleTickets() {
        List<User> users = userRepository.findAll();
        List<Category> categories = categoryRepository.findAll();
        
        User johnDoe = users.stream().filter(u -> u.getName().equals("John Doe")).findFirst().orElse(users.get(0));
        User janeSmith = users.stream().filter(u -> u.getName().equals("Jane Smith")).findFirst().orElse(users.get(1));
        User mikeJohnson = users.stream().filter(u -> u.getName().equals("Mike Johnson")).findFirst().orElse(users.get(2));
        
        Category hardware = categories.stream().filter(c -> c.getName().equals("Hardware")).findFirst().orElse(categories.get(0));
        Category software = categories.stream().filter(c -> c.getName().equals("Software")).findFirst().orElse(categories.get(1));
        Category network = categories.stream().filter(c -> c.getName().equals("Network")).findFirst().orElse(categories.get(2));

        List<Ticket> sampleTickets = Arrays.asList(
            new Ticket("Computer won't start", "My desktop computer won't turn on this morning. I checked the power cable and it seems fine.", johnDoe, hardware),
            new Ticket("Excel keeps crashing", "Microsoft Excel crashes every time I try to open large spreadsheets. This is affecting my work.", janeSmith, software),
            new Ticket("WiFi connection dropping", "My WiFi connection keeps dropping every few minutes. Other devices work fine.", mikeJohnson, network)
        );

        // Set some tickets as resolved for demo
        sampleTickets.get(0).setStatus(Ticket.TicketStatus.RESOLVED);
        sampleTickets.get(0).setResolvedByAi(true);
        sampleTickets.get(0).setUserSatisfaction(4);
        sampleTickets.get(0).setResolution("Issue resolved by checking power connections and restarting the computer.");

        ticketRepository.saveAll(sampleTickets);
        System.out.println("Initialized " + sampleTickets.size() + " sample tickets");

        // Add some sample messages
        for (Ticket ticket : sampleTickets) {
            TicketMessage userMessage = new TicketMessage(ticket, ticket.getDescription(),
                    TicketMessage.MessageSender.USER, ticket.getUser().getName());
            ticketMessageRepository.save(userMessage);

            if (ticket.getStatus() == Ticket.TicketStatus.RESOLVED) {
                TicketMessage aiMessage = new TicketMessage(ticket, ticket.getResolution(),
                        TicketMessage.MessageSender.AI_BOT, "Cognitive Assistant");
                aiMessage.setAiConfidence(85);
                ticketMessageRepository.save(aiMessage);
            }
        }
    }

    private String extractKeywords(String text) {
        // Simple keyword extraction for demo purposes
        return text.toLowerCase()
                .replaceAll("[^a-zA-Z\\s]", "")
                .replaceAll("\\b(the|is|are|was|were|and|or|but|in|on|at|to|for|of|with|by|a|an)\\b", "")
                .replaceAll("\\s+", " ")
                .trim();
    }
} 
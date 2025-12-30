import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.Scanner;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.awt.image.BufferedImage;

public class FitnessChatBot extends JFrame implements ActionListener {
    // GUI declarations
    private JButton sendButton;
    private JTextField userInputField;
    private JPanel chatPanel;
    private JScrollPane scrollPane;
    private Color userBubbleColor = new Color(76, 175, 80);  // Green for user
    private Color botBubbleColor = new Color(240, 240, 240); // Light gray for bot
    private Color userTextColor = Color.WHITE;
    private Color botTextColor = Color.BLACK;
    private Font messageFont = new Font("Segoe UI", Font.PLAIN, 14);
    private Font headerFont = new Font("Segoe UI", Font.BOLD, 16);
    
    // HashMap for storing responses - modified to store multiple responses per key
    private HashMap<String, java.util.List<String>> knowledge;
    
    // User name storage
    private String userName = "User";
    private boolean waitingForName = false;
    
    // For handling unknown questions
    private String lastUnknownQuestion = null;
    private boolean awaitingAnswer = false;
    
    // For workout plan selection
    private boolean waitingForWorkoutPlanType = false;
    
    // Random for selecting responses
    private Random random = new Random();
    
    public FitnessChatBot(String title) {
        // GUI Window settings
        super(title);
        setLayout(new BorderLayout());
        
        // Create header panel with app title and icon
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(76, 175, 80));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        
        JLabel titleLabel = new JLabel("FitBot");
        titleLabel.setFont(headerFont);
        titleLabel.setForeground(Color.WHITE);
        
        // Create an icon for the header
        ImageIcon originalIcon = createDefaultIcon();
        Image scaledImage = originalIcon.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
        ImageIcon scaledIcon = new ImageIcon(scaledImage);
        JLabel iconLabel = new JLabel(scaledIcon);
        
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titlePanel.setBackground(new Color(76, 175, 80));
        titlePanel.add(iconLabel);
        titlePanel.add(titleLabel);
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);
        
        // Create the chat panel with messages
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(Color.WHITE);
        chatPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        scrollPane = new JScrollPane(chatPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);
        
        // Create the bottom panel for user input
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 0));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bottomPanel.setBackground(Color.WHITE);
        
        userInputField = new JTextField();
        userInputField.setFont(messageFont);
        userInputField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        userInputField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    processUserInput();
                }
            }
        });
        
        sendButton = new JButton();
        sendButton.setIcon(createSendIcon());
        sendButton.setBackground(new Color(76, 175, 80));
        sendButton.setForeground(Color.WHITE);
        sendButton.setBorderPainted(false);
        sendButton.setFocusPainted(false);
        sendButton.setPreferredSize(new Dimension(40, 40));
        sendButton.addActionListener(this);
        
        bottomPanel.add(userInputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);
        
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Initialize the knowledge base
        knowledge = new HashMap<String, java.util.List<String>>();
        initializeKnowledge();
        
        // Display welcome message
        addBotMessage("Welcome to FitBot! I can help with workout plans, nutrition advice, and more. How can I assist you today?");
        
        // Add clickable suggested questions
        addSuggestedQuestions();
        
        // Set window properties
        setSize(400, 600);
        setLocationRelativeTo(null); // Center on screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
        
        // Set focus to input field
        userInputField.requestFocus();
    }
    
    private void addSuggestedQuestions() {
        // Create a panel for suggested questions
        JPanel suggestionsPanel = new JPanel(new BorderLayout());
        suggestionsPanel.setOpaque(false);
        suggestionsPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 50));
        
        // Create bot icon
        ImageIcon originalIcon = createDefaultIcon();
        Image scaledImage = originalIcon.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
        ImageIcon scaledIcon = new ImageIcon(scaledImage);
        JLabel iconLabel = new JLabel(scaledIcon);
        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        
        // Create a panel for the suggestions content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(botBubbleColor);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        
        JLabel titleLabel = new JLabel("Here are some questions you might want to ask:");
        titleLabel.setFont(messageFont);
        titleLabel.setForeground(botTextColor);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(10));
        
        // Create clickable question buttons
        String[] questions = {
            "Where is gym location?",
            "How to contact gym?",
            "Would you like to calculate your BMI value?"
        };
        
        for (String question : questions) {
            JButton questionButton = new JButton(question);
            questionButton.setFont(messageFont);
            questionButton.setForeground(new Color(76, 175, 80));
            questionButton.setBackground(Color.WHITE);
            questionButton.setBorderPainted(true);
            questionButton.setBorder(BorderFactory.createLineBorder(new Color(76, 175, 80), 1, true));
            questionButton.setFocusPainted(false);
            questionButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            questionButton.setAlignmentX(Component.LEFT_ALIGNMENT);
            questionButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, questionButton.getPreferredSize().height));
            
            // Add action listener to handle clicks
            questionButton.addActionListener(e -> {
                String selectedQuestion = ((JButton) e.getSource()).getText();
                handleSuggestedQuestion(selectedQuestion);
            });
            
            contentPanel.add(questionButton);
            contentPanel.add(Box.createVerticalStrut(5));
        }
        
        // Create rounded bubble effect
        JPanel bubblePanel = new JPanel(new BorderLayout());
        bubblePanel.setBackground(botBubbleColor);
        bubblePanel.setBorder(new RoundedBorder(botBubbleColor, 15));
        bubblePanel.add(contentPanel);
        
        JPanel wrapperPanel = new JPanel(new BorderLayout());
        wrapperPanel.setOpaque(false);
        wrapperPanel.add(iconLabel, BorderLayout.WEST);
        wrapperPanel.add(bubblePanel, BorderLayout.CENTER);
        
        suggestionsPanel.add(wrapperPanel, BorderLayout.WEST);
        chatPanel.add(suggestionsPanel);
        chatPanel.add(Box.createVerticalStrut(10));
        
        // Update UI
        chatPanel.revalidate();
        chatPanel.repaint();
    }
    
    private void handleSuggestedQuestion(String question) {
        // Display the question as if the user typed it
        addUserMessage(question);
        
        // Process the question
        processQuestion(question);
        
        // Set focus back to input field
        userInputField.requestFocus();
    }
    
    private ImageIcon createDefaultIcon() {
        // Create a default icon if no image is available
        int width = 30;
        int height = 30;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        
        g2d.setColor(Color.WHITE);
        g2d.fillOval(0, 0, width, height);
        g2d.setColor(new Color(76, 175, 80));
        g2d.setFont(new Font("Arial", Font.BOLD, 20));
        g2d.drawString("F", 10, 22);
        g2d.dispose();
        
        return new ImageIcon(image);
    }
    
    private ImageIcon createSendIcon() {
        // Create a send button icon
        int width = 20;
        int height = 20;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        
        g2d.setColor(Color.WHITE);
        int[] xPoints = {0, width, 0};
        int[] yPoints = {0, height/2, height};
        g2d.fillPolygon(xPoints, yPoints, 3);
        g2d.dispose();
        
        return new ImageIcon(image);
    }
    
    private void initializeKnowledge() {
        // Helper method to add a response to the knowledge base
        addKnowledge("hi", "Hello! Welcome to FitBot. How can I help with your fitness journey today?");
        addKnowledge("hello", "Hi there! Ready to crush some fitness goals?");
        addKnowledge("good morning", "Good morning! Ready for a productive fitness day?");
        addKnowledge("good evening", "Good evening! How was your workout today?");
        addKnowledge("how are you", "I'm in peak condition, thanks for asking! How can I help you?");
        addKnowledge("what is your name", "I'm FitBot, your friendly fitness assistant! And your name?");
        addKnowledge("your name", "I'm FitBot, your friendly fitness assistant! And your name?");

        //Workout Plans
        addKnowledge("workout plan for weight loss", "For weight loss, I recommend a combination of cardio and strength training. Try 3 days of HIIT cardio (30 mins) and 2 days of full-body strength training per week. Remember, consistency is key!");
        addKnowledge("building muscle", "To build muscle, focus on progressive overload with compound exercises like squats, deadlifts, bench press, and rows. Aim for 3-4 strength sessions per week with 8-12 reps per set for hypertrophy.");
        addKnowledge("exercises for beginners", "Great beginner exercises include bodyweight squats, push-ups (or knee push-ups), planks, walking lunges, and dumbbell rows. Start with 2-3 sessions per week, focusing on proper form.");
        addKnowledge("home workout", "For a home workout without equipment, try: 3 sets of 15 squats, 10 push-ups, 30-second plank, 12 lunges per leg, and 15 mountain climbers. Rest 60 seconds between sets.");
        addKnowledge("how many days", "For general fitness, 3-5 days per week is ideal. Beginners should start with 2-3 days, while more advanced individuals can train 4-6 days with proper recovery planning.");
        addKnowledge("warm-up", "A good warm-up includes 5-10 minutes of light cardio followed by dynamic stretches targeting the muscles you'll be working. For cool-down, perform static stretches holding each for 20-30 seconds.");

        //Nutrition & Diet
        addKnowledge("eat to lose weight", "For weight loss, create a moderate calorie deficit (300-500 calories below maintenance), prioritize protein (0.8-1g per pound of bodyweight), eat plenty of vegetables, and stay hydrated. Focus on whole, unprocessed foods.");
        addKnowledge("protein", "Most active individuals need 0.7-1g of protein per pound of bodyweight daily. For a 150lb person, that's about 105-150g of protein per day. Good sources include lean meats, eggs, dairy, legumes, and plant-based options like tofu.");
        addKnowledge("meal plan for bulking", "For bulking, eat in a calorie surplus of 300-500 calories above maintenance. Focus on 1.6-2.2g protein per kg bodyweight, plenty of complex carbs, and healthy fats. Eat 4-6 meals per day including pre/post workout nutrition.");
        addKnowledge("intermittent fasting", "Intermittent fasting can be effective for some people. Common protocols include 16:8 (16 hours fasting, 8 hour eating window) or 14:10. It may help with calorie control but isn't necessarily better than regular meal timing.");
        addKnowledge("eat before workout", "Pre-workout: Eat a meal with carbs and moderate protein 2-3 hours before, or a small snack 30-60 minutes before. Post-workout: Consume protein and carbs within 2 hours for optimal recovery.");
        addKnowledge("count calories", "To count calories properly, use a food scale for accuracy, read nutrition labels, use a tracking app like MyFitnessPal, be consistent with logging everything, and adjust based on your results over time.");

        //Scheduling & Reminders
        addKnowledge("workout schedule", "I can help you plan a workout schedule. What are your fitness goals and how many days can you commit to exercise each week?");
        addKnowledge("yoga class", "Yoga is excellent for flexibility, balance, and stress reduction. What type of yoga are you interested in? Hatha is great for beginners, while Vinyasa offers more intensity.");
        addKnowledge("reminder", "Setting reminders for your workouts can improve consistency. Would you like me to suggest some workout reminder apps?");

        //Fitness Goals & Tracking
        addKnowledge("track progress", "Track your progress by: 1) Taking measurements every 2-4 weeks, 2) Logging your workouts, 3) Taking progress photos monthly, 4) Tracking performance metrics like weights lifted or running times, and 5) Using a fitness app or journal.");
        addKnowledge("bmi", "BMI (Body Mass Index) is calculated as weight(kg)/height(m)². While it's a simple screening tool, it doesn't account for muscle mass, body composition, or other factors. What's your height and weight?");
        addKnowledge("calories burned", "Calorie burn varies based on your weight, exercise intensity, and duration. For example, a 150lb person burns roughly 300-400 calories in 30 minutes of moderate jogging. Would you like me to estimate calories for a specific activity?");
        addKnowledge("fitness goals", "SMART fitness goals are Specific, Measurable, Achievable, Relevant, and Time-bound. For example, instead of 'get stronger,' try 'increase my squat by 20 pounds in 8 weeks.' What specific goal would you like to set?");

        //Equipment & Exercises
        addKnowledge("leg press machine", "To use the leg press: 1) Sit with your back against the pad, 2) Place feet shoulder-width apart on the platform, 3) Release the safety handles, 4) Lower the weight until knees form 90° angles, 5) Push through heels to starting position. Start light to learn proper form.");
        addKnowledge("deadlift form", "Proper deadlift form: 1) Feet hip-width apart, 2) Grip bar just outside legs, 3) Hinge at hips with flat back, 4) Keep bar close to shins, 5) Push through heels while keeping core tight, 6) Stand tall at top, shoulders back. Start with light weight to master form.");
        addKnowledge("pull-up alternatives", "Can't do pull-ups yet? Try: 1) Assisted pull-up machine, 2) Resistance band-assisted pull-ups, 3) Lat pulldowns, 4) Inverted rows, 5) Negative pull-ups (jumping up and lowering slowly), or 6) Dead hangs to build grip strength.");
        addKnowledge("resistance bands", "Resistance bands are excellent alternatives to weights! They provide variable resistance through the range of motion and are great for muscle activation. For upper body, try band rows, presses, and curls. For lower body, try band squats, glute bridges, and lateral walks.");

        //Injuries & Recovery
        addKnowledge("back pain", "For back pain after deadlifting, rest from the exercise, apply ice for 15-20 minutes several times daily, and consider gentle mobility work. If pain persists more than a few days or is severe, please consult a healthcare professional.");
        addKnowledge("knee pain", "To avoid knee pain while squatting: 1) Ensure proper form with knees tracking over toes, 2) Strengthen supporting muscles like glutes and hamstrings, 3) Use appropriate depth for your mobility, 4) Consider knee sleeves for support. If pain persists, consult a professional.");
        addKnowledge("sprained ankle", "For a sprained ankle, follow the RICE protocol: Rest, Ice (20 min on, 20 min off), Compression (with a bandage), and Elevation. Avoid weight-bearing exercise until pain subsides. For moderate to severe sprains, please see a healthcare provider.");

        //Gym Information
        addKnowledge("gym location", "Our gym is located at kandy,peradeniya. We're open 24/7 and have ample parking available.");
        addKnowledge("where is gym", "Our gym is located at kandy,peradeniya. We're open 24/7 and have ample parking available.");
        addKnowledge("contact gym", "You can contact our gym at 0767653413 or email us at info@powerfitgym.com. Our staff is available to answer questions from 8am to 8pm daily.");
        addKnowledge("how to contact", "You can contact our gym at (555) 123-4567 or email us at info@powerfitgym.com. Our staff is available to answer questions from 8am to 8pm daily.");
        addKnowledge("opening hours", "Our gym is open Monday-Friday 5am-11pm, Saturday 7am-9pm, and Sunday 8am-8pm. Holiday hours may vary.");
        addKnowledge("personal training", "Yes, we offer personal training services! Our certified trainers can help with customized workout plans, form correction, and motivation. Sessions start at $50/hour with package discounts available.");
        addKnowledge("membership fee", "Our membership options include: Basic (RS:2000/month), Premium (RS: 3000/month with classes included), and Elite (RS:5000/month with personal training sessions). We're currently offering a 7-day free trial for new members!");

        //Personalization Questions
        addKnowledge("plan based on age", "Age is an important factor in fitness planning. Younger individuals may recover faster, while older adults might need more recovery time. What's your age, current fitness level, and goals so I can provide more personalized advice?");
        addKnowledge("diabetic", "For those with diabetes, low to moderate intensity exercise is generally safe. Focus on consistency with a mix of cardio and resistance training. Monitor blood glucose before, during, and after exercise. Please consult your doctor before starting any new fitness program.");
        addKnowledge("marathon", "Marathon training typically spans 16-20 weeks with progressive long runs. You'll need a mix of long runs, tempo runs, speed work, and recovery days. What's your current running base and when is your marathon?");

        //Fitness Myths & Advice
        addKnowledge("supplements", "Supplements aren't necessary to build muscle, but some can be helpful. Protein powder is convenient for meeting protein goals, creatine is well-researched for strength, and caffeine can boost performance. For detailed supplement information, ask me about 'supplement details'.");
        addKnowledge("cardio vs weights", "Neither cardio nor weights is inherently 'better' for fat loss. Cardio typically burns more calories during the session, while strength training builds muscle that increases your resting metabolism. For optimal results, incorporate both into your routine.");
        addKnowledge("belly fat", "Spot reduction is a myth - you can't lose fat from specific areas by targeting them with exercises. Sit-ups strengthen abs but won't specifically burn belly fat. Focus on overall fat loss through calorie deficit, combined with full-body strength training and cardio.");

        // Motivation
        addKnowledge("don't feel like working out", "It's normal to have low motivation days! Try the 5-minute rule: commit to just 5 minutes of activity. Often, you'll continue once you start. Remember why you began this journey, and consider a lighter workout today rather than skipping entirely.");
        addKnowledge("motivate me", "You've got this! Remember: the hardest part is starting. Your future self will thank you for the effort you put in today. Every workout brings you one step closer to your goals, no matter how small that step feels.");
        addKnowledge("fitness quote", "\"The only bad workout is the one that didn't happen.\" - Unknown");
        
        // Goodbye
        addKnowledge("bye", "Good Bye! Hope to see you again soon for more fitness tips!");
        
        // Supplement details
        addKnowledge("supplement details", "I can provide detailed information about various supplements. Would you like to see the full list of supplements I have information about?");
        addKnowledge("supplement list", "I'll show you the list of supplements I have information about. Just a moment...");
        
        // BMI Calculator
        addKnowledge("calculate bmi", "I'd be happy to help you calculate your BMI (Body Mass Index). Please provide your height in meters and weight in kilograms, and I'll calculate it for you.");
        addKnowledge("bmi value", "I'd be happy to help you calculate your BMI (Body Mass Index). Please provide your height in meters and weight in kilograms, and I'll calculate it for you.");
        addKnowledge("calculate your bmi", "I'd be happy to help you calculate your BMI (Body Mass Index). Please provide your height in meters and weight in kilograms, and I'll calculate it for you.");
        
        // Workout plan
        addKnowledge("workout plan", "What type of workout plan are you looking for?\n\n1. Bulking\n2. Fat burn\n3. Maintain");
        addKnowledge("i need a workout plan", "What type of workout plan are you looking for?\n\n1. Bulking\n2. Fat burn\n3. Maintain");
        addKnowledge("i want a workout plan", "What type of workout plan are you looking for?\n\n1. Bulking\n2. Fat burn\n3. Maintain");
    }
    
    // Helper method to add a response to the knowledge base
    private void addKnowledge(String key, String response) {
        if (!knowledge.containsKey(key)) {
            knowledge.put(key, new ArrayList<>());
        }
        knowledge.get(key).add(response);
    }
    
    private void processUserInput() {
        String userQuery = userInputField.getText().trim();
        if (userQuery.isEmpty()) {
            return;
        }
        
        // Display user message
        addUserMessage(userQuery);
        
        // Check if we're waiting for the user's name
        if (waitingForName) {
            userName = userQuery;
            waitingForName = false;
            addBotMessage("Nice to meet you, " + userName + "! How can I help with your fitness goals today?");
        } 
        // Check if we're waiting for workout plan type
        else if (waitingForWorkoutPlanType) {
            waitingForWorkoutPlanType = false;
            processWorkoutPlanType(userQuery);
        }
        // Check if we're waiting for an answer to an unknown question
        else if (awaitingAnswer && lastUnknownQuestion != null) {
            // User is teaching the bot a new response
            addKnowledge(lastUnknownQuestion, userQuery);
            addBotMessage("Thank you, " + userName + "! I've learned how to respond to: \"" + lastUnknownQuestion + "\"");
            awaitingAnswer = false;
            lastUnknownQuestion = null;
        } else {
            // Process the query
            processQuestion(userQuery);
        }
        
        // Clear input field and set focus
        userInputField.setText("");
        userInputField.requestFocus();
    }
    
    // Process questions with fuzzy matching
    private void processQuestion(String question) {
        // Check for special cases first
        String lowercaseQuestion = question.toLowerCase();
        
        // Check if this is a BMI calculation input (height and weight)
        if (lowercaseQuestion.contains("height") && lowercaseQuestion.contains("weight") && 
            (lowercaseQuestion.contains("meter") || lowercaseQuestion.contains("kg") || 
             lowercaseQuestion.contains("bmi") || lowercaseQuestion.contains("body mass index"))) {
            calculateBMI(question);
            return;
        }
        
        if (lowercaseQuestion.contains("your name") || lowercaseQuestion.contains("what is your name")) {
            addBotMessage("I'm FitBot, your friendly fitness assistant! And your name?");
            waitingForName = true;
            return;
        }
        
        if (lowercaseQuestion.contains("bye")) {
            addBotMessage("Good Bye " + userName + "! Hope to see you again soon for more fitness tips!");
            return;
        }
        
        if (lowercaseQuestion.contains("hi") || lowercaseQuestion.contains("hello")) {
            String[] greetings =   { "Hi " + userName + "! Ready to crush some goals?", 
                                    "Hello " + userName + "! Let's get fit together!", 
                                               "Hey there " + userName + "! Ready for some fitness talk?" };
            Random r1 = new Random();
            int n = r1.nextInt(greetings.length);
            addBotMessage(greetings[n]);
            return;
        }
        
        if (lowercaseQuestion.contains("how are you")) {
            String[] responses = { "I'm in peak condition! How about you, " + userName + "?", 
                                    "Feeling strong and ready to help you, " + userName + "!", 
                                    "Energized and ready to assist with your fitness needs!" };
            Random r1 = new Random();
            int n = r1.nextInt(responses.length);
            addBotMessage(responses[n]);
            return;
        }
        
        // Check for workout plan request
        if (lowercaseQuestion.contains("workout plan") || 
            lowercaseQuestion.contains("workout") || 
            lowercaseQuestion.contains("exercise plan")) {
            
            // Ask for workout plan type
            addBotMessage("What type of workout plan are you looking for?\n\n1. Bulking\n2. Fat burn\n3. Maintain");
            waitingForWorkoutPlanType = true;
            return;
        }
        
        if (lowercaseQuestion.contains("supplement details") || 
            lowercaseQuestion.contains("supplement list") || 
            lowercaseQuestion.contains("sulmet details")) {
            showSupplementDetails();
            return;
        }
        
        // Try exact matching first
        boolean exactMatchFound = false;
        for (String key : knowledge.keySet()) {
            String lowercaseKey = key.toLowerCase();
            if (lowercaseKey.contains(lowercaseQuestion) || lowercaseQuestion.contains(lowercaseKey)) {
                java.util.List<String> responses = knowledge.get(key);
                String response = responses.get(random.nextInt(responses.size()));
                
                // Personalize response with user's name if we know it
                if (!userName.equals("User")) {
                    response = response.replaceAll("\\byou\\b", userName).replaceAll("\\byour\\b", userName + "'s");
                }
                addBotMessage(response);
                exactMatchFound = true;
                break;
            }
        }
        
        // If no exact match, try fuzzy matching
        if (!exactMatchFound) {
            String response = getBestMatch(lowercaseQuestion);
            if (response != null) {
                // Personalize response with user's name if we know it
                if (!userName.equals("User")) {
                    response = response.replaceAll("\\byou\\b", userName).replaceAll("\\byour\\b", userName + "'s");
                }
                addBotMessage(response);
            } else {
                // No match found, show the trainBot popup
                showTrainBotPopup(question);
            }
        }
    }
    
    // Process workout plan type selection
    private void processWorkoutPlanType(String input) {
        String lowercaseInput = input.toLowerCase();
        
        if (lowercaseInput.contains("1") || lowercaseInput.contains("bulk")) {
            // Show bulking workout plan
            showWorkoutPlanFromFile("bulkingplan.txt", "Bulking");
        } 
        else if (lowercaseInput.contains("2") || lowercaseInput.contains("fat") || lowercaseInput.contains("burn")) {
            // Show fat burn workout plan
            showWorkoutPlanFromFile("fatburnplan.txt", "Fat Burn");
        } 
        else if (lowercaseInput.contains("3") || lowercaseInput.contains("maintain")) {
            // Show maintain workout plan
            showWorkoutPlanFromFile("maintenance plan.txt", "Maintenance");
        } 
        else {
            // Invalid selection
            addBotMessage("I didn't understand your selection. Please type 1 for Bulking, 2 for Fat Burn, or 3 for Maintain.");
            waitingForWorkoutPlanType = true;
        }
    }
    
    // Show workout plan from file
    private void showWorkoutPlanFromFile(String filename, String planType) {
        try {
            File file = new File(filename);
            Scanner scanner = new Scanner(file);
            StringBuilder planContent = new StringBuilder();
            planContent.append("Here's your ").append(planType).append(" workout plan, ").append(userName).append(":\n\n");
            
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                planContent.append(line).append("\n");
            }
            scanner.close();
            
            addBotMessage(planContent.toString());
        } catch (Exception e) {
            addBotMessage("Sorry, I couldn't find the " + planType.toLowerCase() + " workout plan file. Please make sure " + filename + " exists in the application directory.");
        }
    }
    
    // New method to show the trainBot popup
    private void showTrainBotPopup(String question) {
        // Create a custom dialog
        JDialog trainDialog = new JDialog(this, "Train FitBot", true);
        trainDialog.setLayout(new BorderLayout());
        trainDialog.setSize(400, 250);
        trainDialog.setLocationRelativeTo(this);
        
        // Create the content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Add the question label
        JLabel questionLabel = new JLabel("I don't know how to respond to:");
        questionLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        questionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(questionLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        
        // Add the question text
        JTextArea questionArea = new JTextArea(question);
        questionArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setEditable(false);
        questionArea.setBackground(new Color(240, 240, 240));
        questionArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        questionArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JScrollPane questionScroll = new JScrollPane(questionArea);
        questionScroll.setPreferredSize(new Dimension(350, 60));
        questionScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(questionScroll);
        contentPanel.add(Box.createVerticalStrut(15));
        
        // Add the response label
        JLabel responseLabel = new JLabel("Please teach me how to respond:");
        responseLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        responseLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(responseLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        
        // Add the response text area
        JTextArea responseArea = new JTextArea();
        responseArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        responseArea.setLineWrap(true);
        responseArea.setWrapStyleWord(true);
        responseArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        
        JScrollPane responseScroll = new JScrollPane(responseArea);
        responseScroll.setPreferredSize(new Dimension(350, 80));
        responseScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(responseScroll);
        
        trainDialog.add(contentPanel, BorderLayout.CENTER);
        
        // Add the buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> {
            trainDialog.dispose();
            addBotMessage("Sorry, I didn't understand that. Please try asking in a different way.");
        });
        
        JButton teachButton = new JButton("Teach");
        teachButton.setBackground(new Color(76, 175, 80));
        teachButton.setForeground(Color.GREEN);
        teachButton.addActionListener(e -> {
            String response = responseArea.getText().trim();
            if (!response.isEmpty()) {
                addKnowledge(question, response);
                trainDialog.dispose();
                addBotMessage("Thank you, " + userName + "! I've learned how to respond to: \"" + question + "\"");
                addBotMessage(response); // Also show the response
            } else {
                JOptionPane.showMessageDialog(trainDialog, "Please enter a response to teach me.", "Empty Response", JOptionPane.WARNING_MESSAGE);
            }
        });
        
        buttonsPanel.add(cancelButton);
        buttonsPanel.add(teachButton);
        
        trainDialog.add(buttonsPanel, BorderLayout.SOUTH);
        
        // Show the dialog
        trainDialog.setVisible(true);
    }
    
    // Fuzzy matching using Levenshtein distance
    private String getBestMatch(String userInput) {
        LevenshteinDistance distance = new LevenshteinDistance();

        String bestKey = null;
        int minDistance = Integer.MAX_VALUE;

        for (String key : knowledge.keySet()) {
            int d = distance.apply(userInput.toLowerCase(), key.toLowerCase());
            if (d < minDistance && d <= 3) { // Allow a max distance of 3
                minDistance = d;
                bestKey = key;
            }
        }

        if (bestKey != null) {
            java.util.List<String> responses = knowledge.get(bestKey);
            return responses.get(random.nextInt(responses.size()));
        }

        return null; // Unknown question
    }
    
    // Levenshtein Distance implementation
    private class LevenshteinDistance {
        public int apply(String s1, String s2) {
            int[][] dp = new int[s1.length() + 1][s2.length() + 1];
            
            for (int i = 0; i <= s1.length(); i++) {
                for (int j = 0; j <= s2.length(); j++) {
                    if (i == 0) {
                        dp[i][j] = j;
                    } else if (j == 0) {
                        dp[i][j] = i;
                    } else {
                        dp[i][j] = Math.min(
                            dp[i - 1][j - 1] + (s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1),
                            Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1)
                        );
                    }
                }
            }
            
            return dp[s1.length()][s2.length()];
        }
    }
    
    // New method to calculate BMI
    private void calculateBMI(String input) {
        try {
            // Extract height and weight from the input
            double height = 0;
            double weight = 0;
            
            // Look for height value
            String[] words = input.split("\\s+");
            for (int i = 0; i < words.length - 1; i++) {
                if (isNumeric(words[i])) {
                    double value = Double.parseDouble(words[i]);
                    
                    // Check if this is likely the height (typically 1-2.5 meters)
                    if (value > 0.5 && value < 2.5 && 
                        (words[i+1].toLowerCase().contains("meter") || 
                         words[i+1].toLowerCase().contains("m"))) {
                        height = value;
                    }
                    // Check if this is likely the weight (typically 30-300 kg)
                    else if (value > 20 && value < 500 && 
                             (words[i+1].toLowerCase().contains("kg") || 
                              words[i+1].toLowerCase().contains("kilo"))) {
                        weight = value;
                    }
                }
            }
            
            // If we couldn't find valid height and weight, ask for clarification
            if (height <= 0 || weight <= 0) {
                addBotMessage("I couldn't clearly identify your height and weight. Please provide them in this format: 'My height is X meters and my weight is Y kg'");
                return;
            }
            
            // Calculate BMI
            double bmi = weight / (height * height);
            
            // Round to 1 decimal place
            bmi = Math.round(bmi * 10.0) / 10.0;
            
            // Determine BMI category
            String category;
            if (bmi < 18.5) {
                category = "underweight";
            } else if (bmi < 25) {
                category = "normal weight";
            } else if (bmi < 30) {
                category = "overweight";
            } else {
                category = "obese";
            }
            
            // Provide the result
            StringBuilder response = new StringBuilder();
            response.append("Based on a height of ").append(height).append(" meters and a weight of ")
                    .append(weight).append(" kg, your BMI is ").append(bmi).append(".\n\n");
            response.append("This places you in the ").append(category).append(" category.\n\n");
            response.append("BMI Categories:\n");
            response.append("• Below 18.5: Underweight\n");
            response.append("• 18.5-24.9: Normal weight\n");
            response.append("• 25-29.9: Overweight\n");
            response.append("• 30 and above: Obese\n\n");
            response.append("Remember that BMI is just one health indicator and doesn't account for factors like muscle mass, body composition, age, sex, and ethnicity.");
            
            addBotMessage(response.toString());
        } catch (Exception e) {
            addBotMessage("I had trouble calculating your BMI. Please provide your height in meters and weight in kilograms in a clear format, like: 'My height is 1.75 meters and my weight is 70 kg'");
        }
    }
    
    // Helper method to check if a string is numeric
    private boolean isNumeric(String str) {
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public void showWorkoutPlanList() {
        try {
            File obj = new File("workout plan list.txt");
            Scanner s = new Scanner(obj);
            StringBuilder plans = new StringBuilder("Here are some workout plans I recommend, " + userName + ":\n\n");
            while (s.hasNextLine()) {
                String data = s.nextLine();
                plans.append("• ").append(data).append("\n");
            }
            s.close();
            addBotMessage(plans.toString());
        } catch (Exception e) {
            addBotMessage("Sorry " + userName + ", I couldn't find the workout plan list file.");
        }
    }
    
    public void showSupplementDetails() {
        try {
            File obj = new File("supplementdetails.txt");
            Scanner s = new Scanner(obj);
            StringBuilder supplements = new StringBuilder("Here's the supplement information you requested, " + userName + ":\n\n");
            while (s.hasNextLine()) {
                String data = s.nextLine();
                supplements.append(data).append("\n");
            }
            s.close();
            addBotMessage(supplements.toString());
        } catch (Exception e) {
            addBotMessage("Sorry " + userName + ", I couldn't find the supplement details file. Would you like some general information about supplements instead?");
        }
    }
    
    private void addUserMessage(String message) {
        JPanel messagePanel = new JPanel(new BorderLayout());
        messagePanel.setOpaque(false);
        messagePanel.setBorder(BorderFactory.createEmptyBorder(5, 50, 5, 5));
        
        JTextArea textArea = new JTextArea(message);
        textArea.setFont(messageFont);
        textArea.setForeground(userTextColor);
        textArea.setBackground(userBubbleColor);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(false);
        textArea.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        
        // Create rounded bubble effect
        JPanel bubblePanel = new JPanel(new BorderLayout());
        bubblePanel.setBackground(userBubbleColor);
        bubblePanel.setBorder(new RoundedBorder(userBubbleColor, 15));
        bubblePanel.add(textArea);
        
        messagePanel.add(bubblePanel, BorderLayout.EAST);
        chatPanel.add(messagePanel);
        chatPanel.add(Box.createVerticalStrut(10));
        
        // Update UI
        chatPanel.revalidate();
        chatPanel.repaint();
        
        // Scroll to bottom
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }
    
    private void addBotMessage(String message) {
        JPanel messagePanel = new JPanel(new BorderLayout());
        messagePanel.setOpaque(false);
        messagePanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 50));
        
        // Create bot icon
        ImageIcon originalIcon = createDefaultIcon();
        Image scaledImage = originalIcon.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
        ImageIcon scaledIcon = new ImageIcon(scaledImage);
        JLabel iconLabel = new JLabel(scaledIcon);
        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        
        JTextArea textArea = new JTextArea(message);
        textArea.setFont(messageFont);
        textArea.setForeground(botTextColor);
        textArea.setBackground(botBubbleColor);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(false);
        textArea.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        
        // Create rounded bubble effect
        JPanel bubblePanel = new JPanel(new BorderLayout());
        bubblePanel.setBackground(botBubbleColor);
        bubblePanel.setBorder(new RoundedBorder(botBubbleColor, 15));
        bubblePanel.add(textArea);
        
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);
        contentPanel.add(iconLabel, BorderLayout.WEST);
        contentPanel.add(bubblePanel, BorderLayout.CENTER);
        
        messagePanel.add(contentPanel, BorderLayout.WEST);
        chatPanel.add(messagePanel);
        chatPanel.add(Box.createVerticalStrut(10));
        
        // Update UI
        chatPanel.revalidate();
        chatPanel.repaint();
        
        // Scroll to bottom
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == sendButton) {
            processUserInput();
        }
    }
    
    // Custom rounded border for chat bubbles
    private class RoundedBorder extends AbstractBorder {
        private Color color;
        private int radius;
        
        RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }
        
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setColor(color);
            g2d.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2d.dispose();
        }
        
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(radius / 2, radius / 2, radius / 2, radius / 2);
        }
        
        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }
    
    public static void main(String[] args) {
        // Set look and feel to system default
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Create the chatbot
        SwingUtilities.invokeLater(() -> {
            new FitnessChatBot("FitBot - Fitness Assistant");
        });
    }
}
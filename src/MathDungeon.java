import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.sound.sampled.*;
import javax.swing.*;


public class MathDungeon {
    static java.util.function.Consumer<String> sceneAction;
    static String[] currentDifficulty = {"SD"};
    static JFrame frame;
    static Runnable backToDungeonAction;
    static Runnable gameOverAction;

    // ==== Static field untuk panel minigame & challenge ====
    static JPanel[] miniGamePanels = new JPanel[8];
    static JPanel[] challengePanels = new JPanel[5];
    static boolean lastMinigameSuccess = false;
    static String minigameResultMessage = null;

    // ==== Pity counter untuk sistem kunci ====
    static int pityCounter = 0;

    //untuk menyimpan jumlah challenge yang sudah diselesaikan
    static int challengeComplete = 0;

    static int ambushStep = 0;
    static boolean isPaused = false;
    static boolean hittingSound = false;
    static boolean alreadyPressed = false;
    static int activeChallengeNum = -1;
    static void ambushChange(){
        ambushStep++;
        if(ambushStep >= 15){
            int chance = randomNumber(1, 10);
            if(chance == 3){
                isPaused = true;
                JOptionPane.showMessageDialog(
                    frame,
                    "Kamu masuk ke jebakan musuh",
                    "Ambush",
                    JOptionPane.INFORMATION_MESSAGE
                );
                isPaused = false;
                fight(randomNumber(2, 10));
                ambushStep = 0;
            }else{
                ambushStep = 0;
            }
        }
    }

    static void backToDungeon() {
        if (backToDungeonAction != null) {
            backToDungeonAction.run();
        }
    }

    static int randomNumber(int min, int max) {
        return min + (int)(Math.random() * (max - min + 1));
    }

    static int gcd(int a, int b) {
        while (b != 0) {
            int temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }

    static String[] generateManaQuestion(String difficulty) {
        int topic;

        if (difficulty.equals("SD")) {
            topic = randomNumber(1, 4);

            if (topic == 1) {
                int a = randomNumber(2, 10);
                int b = randomNumber(2, 10);
                int c = randomNumber(2, 10);
                int d = randomNumber(2, 10);
                int e = randomNumber(2, 10);

                int randomize = randomNumber(1, 3);

                if(randomize == 1){
                    return new String[]{
                        a + " + " + b + " x " + c + " - "+d+" + "+e +"= ?",
                        String.valueOf(a + b * c - d + e)
                    };
                }else if(randomize == 2){
                    return new String[]{
                        a + " x " + b + " - " + c + " + "+d+" x "+e +"= ?",
                        String.valueOf(a * b - c + d * e)
                    };
                }else{
                    return new String[]{
                        a + " + " + b + " - " + c + " x "+d+" - "+e +"= ?",
                        String.valueOf(a + b - c * d - e)
                    };
                }
                
            }

            if (topic == 2) {
                int a = randomNumber(1, 10);
                int b = randomNumber(1, 10);

                int c = randomNumber(1, 10);
                int d = randomNumber(1, 10);

                return new String[]{
                    a + "/"+c + " + "+b + "/"+d+" = ? (jawab dalam pecahan atau desimal)",
                    simplifyFraction(a*d + b*c, c*d)
                };
            }

            if (topic == 3) {
                int a = randomNumber(2, 10);
                int b = randomNumber(2, 10);
                int c = randomNumber(2, 5);
                
                int a1 = a*c;
                int b1 = b*c;

                if (Math.random() < 0.5) {
                    return new String[]{
                        "FPB dari " + a1 + " dan " + b1 + " = ?",
                        String.valueOf(gcd(a1, b1))
                    };
                }

                return new String[]{
                    "KPK dari " + a1 + " dan " + b1 + " = ?",
                    String.valueOf((a1 * b1) / gcd(a1, b1))
                };
            }

            int panjang = randomNumber(2, 15);
            int lebar = randomNumber(2, 15);

            int randomize = randomNumber(1, 5);

            if(randomize == 1){
                return new String[]{
                    "Persegi panjang memiliki panjang " + panjang
                    + " cm dan lebar " + lebar
                    + " cm. Berapa luasnya?",
                    String.valueOf(panjang * lebar)
                };
            }else if(randomize == 2){
                return new String[]{
                    "Persegi panjang memiliki panjang " + panjang
                    + " cm dan lebar " + lebar
                    + " cm. Berapa kelilingnya?",
                    String.valueOf(2 * (panjang + lebar))
                };
            }else if(randomize == 3){
                return new String[]{
                    "Persegi memiliki panjang sisi " + panjang
                    + " cm. Berapa kelilingnya?",
                    String.valueOf(4 * panjang)
                };
            }else if(randomize == 4){
                return new String[]{
                    "Persegi memiliki panjang sisi " + panjang
                    + " cm. Berapa luasnya?",
                    String.valueOf(panjang * panjang)
                };
            }else if(randomize == 5){
                if(panjang%2 !=0 && lebar%2!= 0){
                    panjang += 1;
                }
                return new String[]{
                    "Segitiga memiliki panjang alas " + panjang
                    + " cm dan tinggi "+lebar+" cm. Berapa luasnya?",
                    String.valueOf(panjang * lebar/2)
                };
            }

            
        }

        if (difficulty.equals("SMP")) {
            topic = randomNumber(1, 6);

            if (topic == 1) {
                int a = randomNumber(2, 20);
                int b = randomNumber(2, 3);

                return new String[]{
                    a + "^" + b + " = ?",
                    String.valueOf((int)Math.pow(a, b))
                };
            }

            if (topic == 2) {
                int a = randomNumber(2, 10);
                int b = randomNumber(2, 50);
                int multiplier = randomNumber(2, 100);

                return new String[]{
                    "Perbandingan A : B = " + a + " / " + b
                    + ". Jika A = " + (a * multiplier)
                    + ", berapa nilai B?",
                    String.valueOf(b * multiplier)
                };
            }

            if (topic == 3) {
                int a = randomNumber(-8, 8);
                int x = randomNumber(-10, 10);
                int b = randomNumber(-15, 15);
                int result = a * x + b;
                return new String[]{
                    a + "x + " + b + " = " + result + ". Berapa x?",
                    String.valueOf(x)
                };
            }

            if (topic == 4) {
                int[][] triples = {
                    {3, 4, 5},
                    {5, 12, 13},
                    {8, 15, 17},
                    {6, 8, 10},
                    {9, 12, 15},
                    {10, 24, 26},
                    {7, 24, 25},
                    {9, 40, 41},
                };

                int[] triple = triples[randomNumber(0, triples.length - 1)];

                return new String[]{
                    "Segitiga siku-siku memiliki sisi tegak "
                    + triple[0] + " cm dan " + triple[1]
                    + " cm. Berapa sisi miringnya?",
                    String.valueOf(triple[2])
                };
            }

            if (topic == 5) {
                int p = randomNumber(2, 30);
                int l = randomNumber(2, 30);
                int t = randomNumber(2, 20);

                return new String[]{
                    "Balok memiliki panjang " + p + " cm, lebar "
                    + l + " cm, dan tinggi " + t
                    + " cm. Berapa volumenya?",
                    String.valueOf(p * l * t)
                };
            }

            int a = randomNumber(1, 20);
            int b = randomNumber(1, 20);
            int c = randomNumber(1, 20);
            int d = randomNumber(1, 20);
            int e = randomNumber(1, 20);

            return new String[]{
                "Tentukan mean dari data: "
                + a + ", " + b + ", " + c + ", " + d + ", " + e,
                String.valueOf((a + b + c + d + e) / 5.0)
            };
        }

        topic = randomNumber(1, 6);

        if (topic == 1) {
            int awal = randomNumber(1, 10);
            int beda = randomNumber(-10, 10);
            int suku = randomNumber(5, 10);

            return new String[]{
                "Barisan aritmetika memiliki suku pertama "
                + awal + " dan beda " + beda
                + ". Berapa suku ke-" + suku + "?",
                String.valueOf(awal + (suku - 1) * beda)
            };
        }

        if (topic == 2) {
            int angle = randomNumber(1, 13);

            if (angle == 1) {
                return new String[]{"sin 0 derajat = ? (pakai titik untuk decimal)", "0"};
            } else if (angle == 2) {
                return new String[]{"sin 30 derajat = ? (pakai titik untuk decimal)", "0.5"};
            } else if (angle == 3) {
                return new String[]{"sin 90 derajat = ? (pakai titik untuk decimal)", "1"};
            } else if (angle == 4) {
                return new String[]{"sin 37 derajat = ? (pakai titik untuk decimal)", "0.6"};
            } else if (angle == 5) {
                return new String[]{"sin 53 derajat = ? (pakai titik untuk decimal)", "0.8"};
            } else if (angle == 6) {
                return new String[]{"cos 0 derajat = ? (pakai titik untuk decimal)", "1"};
            } else if (angle == 7) {
                return new String[]{"cos 60 derajat = ? (pakai titik untuk decimal)", "0.5"};
            } else if (angle == 8) {
                return new String[]{"cos 37 derajat = ? (pakai titik untuk decimal)", "0.8"};
            } else if (angle == 9) {
                return new String[]{"cos 53 derajat = ? (pakai titik untuk decimal)", "0.6"};
            } else if (angle == 10) {
                return new String[]{"cos 90 derajat = ? (pakai titik untuk decimal)", "0"};
            } else if (angle == 11) {
                return new String[]{"tan 0 derajat = ? (pakai titik untuk decimal)", "0"};
            } else if (angle == 12) {
                return new String[]{"tan 45 derajat = ? (pakai titik untuk decimal)", "1"};
            } else if (angle == 13) {
                return new String[]{"tan 37 derajat = ? (pakai titik untuk decimal)", "0.75"};
            }
        }

        if (topic == 3) {
            int total = randomNumber(4, 20);
            int favorable = randomNumber(1, total - 1);
            int randomize = randomNumber(1, 2);

            if(randomize == 1){
                return new String[]{
                    "Ada " + total + " kemungkinan yang sama besar. "
                    + favorable + " di antaranya adalah kejadian tidak diinginkan. "
                    + "Berapa peluangnya? (jawab dalam pecahan sederhana)",
                    simplifyFraction(total - favorable, total)
                };
            }else{
                return new String[]{
                    "Ada " + total + " kemungkinan yang sama besar. "
                    + favorable + " di antaranya adalah kejadian yang diinginkan. "
                    + "Berapa peluangnya? (jawab dalam pecahan sederhana)",
                    simplifyFraction(favorable, total)
                };
            }
            
        }

        if (topic == 4) {
            int x = randomNumber(-20, 20);
            int y = randomNumber(-20, 20);
            int a = randomNumber(1, 5);
            int b = randomNumber(1, 5);
            int randomize = randomNumber(1, 3);
            if(randomize == 1){
                return new String[]{
                    "Diketahui x + y = " + (x + y)
                    + " dan x - y = " + (x - y)
                    + ". Berapa nilai x?",
                    String.valueOf(x)
                };
            }else if(randomize == 2){
                return new String[]{
                    "Diketahui x + y = " + (x + y)
                    + " dan x - y = " + (x - y)
                    + ". Berapa nilai y?",
                    String.valueOf(y)
                };
            }else if(randomize == 3){
                return new String[]{
                    "Diketahui "+a+"x + "+b+"y = " + (a*x + b*y)
                    + " dan "+a+"x - "+b+"y = " + (a*x - b*y)
                    + ". Berapa nilai x?",
                    String.valueOf(x)
                };
            }else{
                int c = b;
                while (c == b) c = randomNumber(1, 5);
                return new String[]{
                    "Diketahui "+a+"x + "+b+"y = " + (a*x + b*y)
                    + " dan "+a+"x + "+c+"y = " + (a*x + c*y)
                    + ". Berapa nilai y?",
                    String.valueOf(y)
                };
            }
            
        }

        if (topic == 5) {
            int x = randomNumber(-10, 10);
            int y = randomNumber(-10, 10);

            while (x == y) {
                y = randomNumber(-10, 10);
            }

            int randomize = randomNumber(1, 2);

            if (randomize == 1) {
                return new String[]{
                    "Persamaan ax² + bx + c = 0 memiliki akar "
                    + x + " dan " + y + ". Berapa nilai b/a?",
                    String.valueOf(-(x + y))
                };

            } else {
                int a = randomNumber(1, 5);

                int b = -a * (x + y);
                int c = a * x * y;

                return new String[]{
                    "Persamaan " + a + "x² "
                    + (b >= 0 ? "+ " : "- ") + Math.abs(b) + "x "
                    + (c >= 0 ? "+ " : "- ") + Math.abs(c)
                    + " = 0 memiliki dua akar. Berapa hasil perkalian akarnya?",
                    String.valueOf(x * y)
                };
            }
            
        }

        int a = randomNumber(-8, 8);
        int b = randomNumber(-8, 8);
        int c = randomNumber(-8, 8);
        int d = randomNumber(-8, 8);

        return new String[]{
            "Tentukan determinan matriks [["
            + a + ", " + b + "], [" + c + ", " + d + "]]",
            String.valueOf(a * d - b * c)
        };
    }

    static String simplifyFraction(int numerator, int denominator) {
        int divisor = gcd(numerator, denominator);

        numerator /= divisor;
        denominator /= divisor;

        if (denominator == 1) {
            return String.valueOf(numerator);
        }

        return numerator + "/" + denominator;
    }

    static boolean showManaQuestion() {
        String[] question = generateManaQuestion(currentDifficulty[0]);

        JDialog dialog = new JDialog(
            SwingUtilities.getWindowAncestor(fightPanel),
            "Mana Recovery",
            java.awt.Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setSize(450, 250);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(fightPanel);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setBackground(Color.BLACK);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("MANA RECOVERY");
        title.setForeground(Color.CYAN);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel questionLabel = new JLabel(
            "<html><div style='text-align:center;'>"
            + question[0]
            + "</div></html>"
        );
        questionLabel.setForeground(Color.WHITE);
        questionLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        questionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField answerField = new JTextField();
        answerField.setMaximumSize(new Dimension(300, 35));
        answerField.setFont(new Font("Arial", Font.PLAIN, 16));
        answerField.setHorizontalAlignment(JTextField.CENTER);

        JButton answerButton = new JButton("Jawab");
        answerButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        boolean[] correct = {false};

        answerButton.addActionListener(e -> {
            String answer = answerField.getText().trim();

            try {
                double userAnswer;

                if (answer.contains("/")) {
                    String[] fraction = answer.split("/");
                    userAnswer = Double.parseDouble(fraction[0].trim())
                            / Double.parseDouble(fraction[1].trim());
                } else {
                    userAnswer = Double.parseDouble(answer.replace(',', '.'));
                }

                double correctAnswer;

                if (question[1].contains("/")) {
                    String[] fraction = question[1].split("/");
                    correctAnswer = Double.parseDouble(fraction[0].trim())
                                / Double.parseDouble(fraction[1].trim());
                } else {
                    correctAnswer = Double.parseDouble(question[1]);
                }

                correct[0] = Math.abs(userAnswer - correctAnswer) < 0.000001;

            } catch (Exception ex) {
                correct[0] = false;
            }

            dialog.dispose();
        });

        answerField.addActionListener(e -> answerButton.doClick());

        panel.add(title);
        panel.add(Box.createVerticalStrut(25));
        panel.add(questionLabel);
        panel.add(Box.createVerticalStrut(20));
        panel.add(answerField);
        panel.add(Box.createVerticalStrut(15));
        panel.add(answerButton);

        dialog.add(panel);
        dialog.setVisible(true);

        return correct[0];
    }


    // === FIGHT SCENE ===
    static JPanel fightPanel;
    static int playerHP = 100;
    static final int PLAYER_MAX_HP = 100;
    static int playerMana = 100;
    static final int PLAYER_MAX_MANA = 100;

    static String[] playerSkills = {
        "Strike",
        "Fatal Strike",
        "Oblivon",
        "Arcane Burst",
        "Slash"
    };

    static String[] playerSupports = {
        "Defense",
        "Healing",
        "Magic",
        "Strength"
    };

    static String [][] playerItems = new String[5][2];

    // Menambahkan item ke inventory. Item yang sama akan menambah jumlahnya.
    static void addInventoryItem(String itemName, int quantity) {
        if (itemName == null || quantity <= 0) return;

        for (int i = 0; i < playerItems.length; i++) {
            if (itemName.equals(playerItems[i][0])) {
                int current = 0;
                try {
                    current = Integer.parseInt(playerItems[i][1]);
                } catch (Exception ignored) {
                    current = 0;
                }
                playerItems[i][1] = String.valueOf(current + quantity);
                return;
            }
        }

        for (int i = 0; i < playerItems.length; i++) {
            if (playerItems[i][0] == null || playerItems[i][0].trim().isEmpty()) {
                playerItems[i][0] = itemName;
                playerItems[i][1] = String.valueOf(quantity);
                return;
            }
        }

        // Jika inventory penuh, item tetap ditambahkan ke slot terakhir yang sama.
        int last = playerItems.length - 1;
        if (itemName.equals(playerItems[last][0])) {
            int current = 0;
            try { current = Integer.parseInt(playerItems[last][1]); } catch (Exception ignored) {}
            playerItems[last][1] = String.valueOf(current + quantity);
        } else {
            JOptionPane.showMessageDialog(frame,
                "Inventory penuh. Healing Potion tidak dapat ditambahkan.",
                "Inventory", JOptionPane.WARNING_MESSAGE);
        }
    }

    static java.util.function.IntConsumer fightAction;
    static java.util.function.Consumer<Boolean> bossEndingAction;

    static Clip fightBgm;
    static Clip endingBgm;

    static void playFightMusic() {
        stopFightMusic();
        try {
            File musicFile = new File("src/element/FightSong.wav");
            AudioInputStream audio = AudioSystem.getAudioInputStream(musicFile);
            fightBgm = AudioSystem.getClip();
            fightBgm.open(audio);
            if (fightBgm.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl volume = (FloatControl) fightBgm.getControl(FloatControl.Type.MASTER_GAIN);
                volume.setValue(-5.0f);  // -10 dB = lebih pelan
            }
            fightBgm.loop(Clip.LOOP_CONTINUOUSLY);
            fightBgm.start();
        } catch (Exception e) {
            System.out.println("Fight music error: " + e.getMessage());
        }
    }

    static void stopFightMusic() {
        if (fightBgm != null) {
            fightBgm.stop();
            fightBgm.close();
            fightBgm = null;
        }
    }

    static void playEndingMusic() {
        stopEndingMusic();
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(
                new File("src/element/endingSong.wav")
            );
            endingBgm = AudioSystem.getClip();
            endingBgm.open(audio);
            endingBgm.start();
        } catch (Exception e) {
            System.out.println("Ending music error: " + e.getMessage());
        }
    }

    static void stopEndingMusic() {
        if (endingBgm != null) {
            endingBgm.stop();
            endingBgm.close();
            endingBgm = null;
        }
    }

    static void playFightSound(String path) {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(new File(path));
            Clip sound = AudioSystem.getClip();
            sound.open(audio);
            if (sound.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl volume = (FloatControl) sound.getControl(FloatControl.Type.MASTER_GAIN);
                volume.setValue(2.0f);  // -10 dB = lebih pelan
            }
            sound.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    sound.close();
                }
            });
            sound.start();
        } catch (Exception e) {
            System.out.println("Fight sound error (" + path + "): " + e.getMessage());
        }
    }

    static BufferedImage loadFightImage(String path) {
        try {
            return ImageIO.read(new File(path));
        } catch (Exception e) {
            System.out.println("Image not found: " + path);
            return null;
        }
    }

   
    static int getSkillDamage(String skillName) {
        if (skillName == null) return 0;

        switch (skillName) {
            case "Strike": return 10;
            case "Slash": return 18;
            case "Arcane Burst": return 30;
            case "Fatal Strike": return 50;
            case "Oblivion":
            case "Oblivon": return 100;
            default: return 0;
        }
    }

    static int getSkillMana(String skillName) {
        if (skillName == null) return 0;

        switch (skillName) {
            case "Strike": return 5;
            case "Slash": return 10;
            case "Arcane Burst": return 25;
            case "Fatal Strike": return 50;
            case "Oblivion":
            case "Oblivon": return 70;
            default: return 0;
        }
    }


    static void setFightHover(JButton button, JLabel descriptionLabel,
                              String[] message, String description) {
        button.setToolTipText(description);
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                descriptionLabel.setText(description);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                descriptionLabel.setText("What will you do?");
            }
        });
    }

    static void fight(int enemyType) {
        int hpEnemy = 100;
        int maxEnemy = 100;
        String enemyName = "Boss";
        String[] enemySkills = new String[]{};
        int[] enemyDamage = new int[]{};
        int[] enemyChanceDamage = new int[]{};

        String[] enemySupport = new String[]{};
        float[] enemySupportValue = new float[]{};
        int[] enemyChanceSupport = new int[]{};

        if (enemyType == 1) {
            enemyName = "Boss";
            hpEnemy = 1000;
            enemySkills = new String[]{"Strike", "Heavy Strike"};
            enemyDamage = new int[]{10, 15};
            enemyChanceDamage = new int[]{5, 5};
            enemySupport = new String[]{"Heal", "Waiting"};
            enemySupportValue = new float[]{15f, 0f};
            enemyChanceSupport = new int[]{5,5};

        } else if (enemyType == 2) {
            enemyName = "Goblin";
            hpEnemy = 35;
            enemySkills = new String[]{"Strike", "Double Strike"};
            enemyDamage = new int[]{7, 12};
            enemyChanceDamage = new int[]{12, 8};

        } else if (enemyType == 3) {
            enemyName = "Skeleton";
            hpEnemy = 45;
            enemySkills = new String[]{"Strike"};
            enemyDamage = new int[]{5};
            enemyChanceDamage = new int[]{10};
            enemySupport = new String[]{"Defense"};
            enemySupportValue = new float[]{0.5f};
            enemyChanceSupport = new int[]{10};

        } else if (enemyType == 4) {
            enemyName = "Slime";
            hpEnemy = 35;
            enemySkills = new String[]{"Strike"};
            enemyDamage = new int[]{2};
            enemyChanceDamage = new int[]{15};
            enemySupport = new String[]{"Poison"};
            enemySupportValue = new float[]{5f};
            enemyChanceSupport = new int[]{5};

        } else if (enemyType == 5) {
            enemyName = "Golem";
            hpEnemy = 70;
            enemySkills = new String[]{"Strike"};
            enemyDamage = new int[]{5};
            enemyChanceDamage = new int[]{10};
            enemySupport = new String[]{"Defense", "Waiting"};
            enemySupportValue = new float[]{20f, 0f};
            enemyChanceSupport = new int[]{5, 5};

        } else if (enemyType == 6) {
            enemyName = "Cursed Knight";
            hpEnemy = 40;
            enemySkills = new String[]{"Strike"};
            enemyDamage = new int[]{8};
            enemyChanceDamage = new int[]{10};
            enemySupport = new String[]{"Weaken"};
            enemySupportValue = new float[]{25f};
            enemyChanceSupport = new int[]{10};

        } else if (enemyType == 7) {
            enemyName = "Iron Giant";
            hpEnemy = 65;
            enemySkills = new String[]{"Strike", "Breach"};
            enemyDamage = new int[]{10, 15};
            enemyChanceDamage = new int[]{5, 5};
            enemySupport = new String[]{"Weaken", "Waiting"};
            enemySupportValue = new float[]{25f, 0f};
            enemyChanceSupport = new int[]{5, 5};

        } else if (enemyType == 8) {
            enemyName = "Assasin";
            hpEnemy = 30;
            enemySkills = new String[]{"Strike", "Critical"};
            enemyDamage = new int[]{15, 35};
            enemyChanceDamage = new int[]{10, 5};
            enemySupport = new String[]{"Strenght"};
            enemySupportValue = new float[]{20f};
            enemyChanceSupport = new int[]{5};

        } else if (enemyType == 9) {
            enemyName = "Mimic";
            hpEnemy = 50;
            enemySupport = new String[]{"Copy", "Heal"};
            enemySupportValue = new float[]{50f, 20f};
            enemyChanceSupport = new int[]{10, 10};

        } else if (enemyType == 10) {
            enemyName = "Witches";
            hpEnemy = 40;
            enemySupport = new String[]{"Poison", "Heal", "Weaken"};
            enemySupportValue = new float[]{15f, 20f, 30f};
            enemyChanceSupport = new int[]{7, 7, 5};

        } else {
            System.out.println("ERROR MUSUH TIDAK DIKENALI");
            return;
        }

        maxEnemy = hpEnemy;

        final String finalEnemyName = enemyName;
        final int finalMaxEnemy = maxEnemy;
        final String[] finalEnemySkills = enemySkills;
        final int[] finalEnemyDamage = enemyDamage;
        final String[] finalEnemySupport = enemySupport;
        final float[] finalEnemySupportValue = enemySupportValue;
        final int[] finalEnemyChanceDamage = enemyChanceDamage;
        final int[] finalEnemyChanceSupport = enemyChanceSupport;

        if (fightAction != null) {
            fightAction.accept(enemyType);
        }

        // ==== FIX MUSIC: stop exploration & home, play fight ====
        stopExplorationMusic();
        stopMusic();
        playFightMusic();

        final int[] enemyHP = {hpEnemy};
        final int[] playerCurrentHP = {Math.min(playerHP, PLAYER_MAX_HP)};
        final boolean[] playerDefense = {false};
        final boolean[] enemyDefense = {false};
        final boolean[] playerStrength = {false};
        final boolean[] enemyStrength = {false};
        final int[] playerPoisonTurns = {0};
        final int[] enemyPoisonTurns = {0};
        final int[] playerPoisonDamage = {5};
        final int[] enemyPoisonDamage = {5};
        final int[] playerWeakenTurns = {0};
        final int[] enemyWeakenTurns = {0};
        final boolean[] battleEnded = {false};
        final boolean[] enemyBusy = {false};
        final String[] message = {"What will you do?"};

        fightPanel.removeAll();
        fightPanel.setLayout(new BorderLayout());
        fightPanel.setBackground(Color.BLACK);

        JPanel battlePanel = new JPanel(new BorderLayout());
        battlePanel.setBackground(Color.BLACK);

        BufferedImage playerImage = loadFightImage("src/element/playerDuel.png");
        BufferedImage enemyImage = loadFightImage(
            "src/element/" + finalEnemyName.replace(" ", "") + "Duel.png"
        );
        BufferedImage attackedImage = loadFightImage("src/element/attacked.png");
        BufferedImage warBackground = loadFightImage("src/element/war.jpeg");

        class BattleStage extends JPanel {
            double playerOffset = 0;
            double enemyOffset = 0;
            double playerBreath = 0;
            double enemyBreath = 0;
            boolean playerFlash = false;
            boolean enemyFlash = false;
            boolean playerSlashed = false;
            boolean enemySlashed = false;

            BattleStage() {
                setBackground(Color.BLACK);
                setPreferredSize(new Dimension(800, 340));
                setOpaque(true);
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                if (warBackground != null) {
                    g.drawImage(warBackground, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(Color.BLACK);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                   RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                int centerY = Math.max(150, getHeight() / 2 + 10);
                int spriteW = 190;
                int spriteH = 210;
                int playerX = getWidth() / 4 - spriteW / 2 + (int) playerOffset;
                int enemyX = getWidth() * 3 / 4 - spriteW / 2 + (int) enemyOffset;
                int playerH = spriteH + (int) (playerBreath * 9);
                int enemyH = spriteH + (int) (enemyBreath * 9);
                int playerY = centerY - playerH / 2;
                int enemyY = centerY - enemyH / 2;

                if (playerImage != null) {
                    g.drawImage(playerImage, playerX, playerY, spriteW, playerH, null);
                } else {
                    g.setColor(Color.BLUE);
                    g.fillRoundRect(playerX, playerY, spriteW, spriteH, 25, 25);
                    g.setColor(Color.WHITE);
                    g.drawString("PLAYER", playerX + 65, centerY);
                }

                if (enemyImage != null) {
                    g.drawImage(enemyImage, enemyX, enemyY, spriteW, enemyH, null);
                } else {
                    g.setColor(Color.RED);
                    g.fillRoundRect(enemyX, enemyY, spriteW, spriteH, 25, 25);
                    g.setColor(Color.WHITE);
                    g.drawString(finalEnemyName, enemyX + 55, centerY);
                }

                if (playerSlashed && attackedImage != null) {
                    g.drawImage(attackedImage, playerX-20, playerY - 35, 220, 255, null);
                }
                if (enemySlashed && attackedImage != null) {
                    g.drawImage(attackedImage, enemyX -20, enemyY - 35, 220, 255, null);
                }
                g.dispose();
            }
        }

        BattleStage stage = new BattleStage();

        Timer breathingTimer = new Timer(90, null);
        final double[] breathPhase = {0};
        breathingTimer.addActionListener(e -> {
            breathPhase[0] += 0.13;
            stage.playerBreath = Math.sin(breathPhase[0]);
            stage.enemyBreath = Math.sin(breathPhase[0] + 0.8);
            stage.repaint();
        });
        breathingTimer.start();

        java.util.function.BiConsumer<Boolean, Runnable> animateAttack =
            (playerAttacks, afterAnimation) -> {
                final int[] elapsed = {0};
                final int duration = 520;
                final int spriteW = 190;
                final int attackDistance = stage.getWidth() / 2 - spriteW - 120;
                Timer attackTimer = new Timer(16, null);
                attackTimer.addActionListener(ev -> {
                    elapsed[0] += 16;
                    double t = Math.min(1.0, elapsed[0] / (double) duration);
                    double offset;
                    if (t < 0.42) {
                        offset = t / 0.42;
                    } else {
                        offset = 1.0 - (t - 0.42) / 0.58;
                    }
                    offset = Math.max(0, offset);
                    if (playerAttacks) {
                        stage.playerOffset = offset * attackDistance;
                        if (elapsed[0] >= 210 && !stage.enemySlashed) {
                            stage.enemySlashed = true;
                            stage.enemyFlash = true;
                            if(hittingSound){
                                playFightSound("src/element/Crash.wav");
                                hittingSound = false;
                            }
                        }
                        if (elapsed[0] >= 360) {
                            stage.enemySlashed = false;
                            stage.enemyFlash = false;
                        }
                    } else {
                        stage.enemyOffset = -offset * attackDistance;
                        if (elapsed[0] >= 210 && !stage.playerSlashed) {
                            stage.playerSlashed = true;
                            stage.playerFlash = true;
                            if(hittingSound){
                                playFightSound("src/element/Crash.wav");
                                hittingSound = false;
                            }
                            
                        }
                        if (elapsed[0] >= 360) {
                            stage.playerSlashed = false;
                            stage.playerFlash = false;
                        }
                    }
                    stage.repaint();
                    if (elapsed[0] >= duration) {
                        attackTimer.stop();
                        stage.playerOffset = 0;
                        stage.enemyOffset = 0;
                        stage.playerFlash = false;
                        stage.enemyFlash = false;
                        stage.playerSlashed = false;
                        stage.enemySlashed = false;
                        stage.repaint();
                        afterAnimation.run();
                    }
                });
                attackTimer.start();
            };

        JPanel characterPanel = new JPanel(new GridLayout(1, 2));
        characterPanel.setBackground(new Color(35, 35, 35));

        JPanel playerPanel = new JPanel();
        playerPanel.setLayout(new BoxLayout(playerPanel, BoxLayout.Y_AXIS));
        playerPanel.setBackground(new Color(35, 35, 35));

        JLabel playerName = new JLabel("PLAYER");
        playerName.setForeground(Color.WHITE);
        playerName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JProgressBar playerHPBar = new JProgressBar(0, PLAYER_MAX_HP);
        playerHPBar.setValue(playerCurrentHP[0]);
        playerHPBar.setStringPainted(true);
        playerHPBar.setString(playerCurrentHP[0] + " / " + PLAYER_MAX_HP);
        playerHPBar.setForeground(new Color(80, 200, 0));
        playerHPBar.setBackground(Color.DARK_GRAY);
        playerHPBar.setMaximumSize(new Dimension(220, 25));

        JProgressBar playerManaBar = new JProgressBar(0, PLAYER_MAX_MANA);
        playerManaBar.setValue(playerMana);
        playerManaBar.setStringPainted(true);
        playerManaBar.setString(playerMana + " / " + PLAYER_MAX_MANA);
        playerManaBar.setForeground(Color.BLUE);
        playerManaBar.setBackground(Color.DARK_GRAY);
        playerManaBar.setMaximumSize(new Dimension(220, 25));

        playerPanel.add(Box.createVerticalGlue());
        playerPanel.add(playerName);
        playerPanel.add(Box.createVerticalStrut(8));
        playerPanel.add(playerHPBar);
        playerPanel.add(Box.createVerticalStrut(5));
        playerPanel.add(playerManaBar);
        playerPanel.add(Box.createVerticalGlue());

        JPanel enemyPanel = new JPanel();
        enemyPanel.setLayout(new BoxLayout(enemyPanel, BoxLayout.Y_AXIS));
        enemyPanel.setBackground(new Color(35, 35, 35));

        JLabel enemyNameLabel = new JLabel(finalEnemyName);
        enemyNameLabel.setForeground(Color.WHITE);
        enemyNameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JProgressBar enemyHPBar = new JProgressBar(0, finalMaxEnemy);
        enemyHPBar.setValue(enemyHP[0]);
        enemyHPBar.setStringPainted(true);
        enemyHPBar.setString(enemyHP[0] + " / " + finalMaxEnemy);
        enemyHPBar.setForeground(Color.RED);
        enemyHPBar.setBackground(Color.DARK_GRAY);
        enemyHPBar.setMaximumSize(new Dimension(220, 25));

        enemyPanel.add(Box.createVerticalGlue());
        enemyPanel.add(enemyNameLabel);
        enemyPanel.add(Box.createVerticalStrut(8));
        enemyPanel.add(enemyHPBar);
        enemyPanel.add(Box.createVerticalGlue());

        characterPanel.add(playerPanel);
        characterPanel.add(enemyPanel);

        JPanel topArea = new JPanel(new BorderLayout());
        topArea.setBackground(new Color(35, 35, 35));
        topArea.add(characterPanel, BorderLayout.NORTH);
        topArea.add(stage, BorderLayout.CENTER);
        battlePanel.add(topArea, BorderLayout.CENTER);

        JPanel optionArea = new JPanel(new BorderLayout());
        optionArea.setBackground(Color.BLACK);
        optionArea.setPreferredSize(new Dimension(800, 190));

        JLabel messageLabel = new JLabel(message[0]);
        messageLabel.setForeground(Color.WHITE);
        messageLabel.setFont(new Font("Arial", Font.BOLD, 16));
        messageLabel.setBorder(BorderFactory.createEmptyBorder(10, 15, 4, 15));

        JLabel actionDescriptionLabel = new JLabel("What will you do?");
        actionDescriptionLabel.setForeground(new Color(190, 190, 190));
        actionDescriptionLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        actionDescriptionLabel.setBorder(BorderFactory.createEmptyBorder(2, 15, 5, 15));

        JPanel buttonPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        buttonPanel.setBackground(Color.BLACK);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));
        JPanel messageArea = new JPanel();
        messageArea.setLayout(new BoxLayout(messageArea, BoxLayout.Y_AXIS));
        messageArea.setBackground(Color.BLACK);
        messageArea.add(messageLabel);
        messageArea.add(actionDescriptionLabel);
        optionArea.add(messageArea, BorderLayout.NORTH);
        optionArea.add(buttonPanel, BorderLayout.CENTER);
        battlePanel.add(optionArea, BorderLayout.SOUTH);

        Runnable updateHP = () -> {
            playerHPBar.setValue(playerCurrentHP[0]);
            playerHPBar.setString(playerCurrentHP[0] + " / " + PLAYER_MAX_HP);
            playerManaBar.setValue(playerMana);
            playerManaBar.setString(playerMana + " / " + PLAYER_MAX_MANA);
            enemyHPBar.setValue(enemyHP[0]);
            enemyHPBar.setString(enemyHP[0] + " / " + finalMaxEnemy);
            playerHP = playerCurrentHP[0];
            playerHPBar.repaint();
            playerManaBar.repaint();
            enemyHPBar.repaint();
        };

        final Runnable[] enemyTurn = new Runnable[1];
        final Runnable[] showMainMenu = new Runnable[1];

        java.util.function.Consumer<Boolean> finishBattle = (won) -> {
            breathingTimer.stop();
            stopFightMusic();

            // Kekalahan selalu langsung menuju kartu Game Over.
            // Kemenangan Boss tetap menggunakan ending khusus yang sudah ada.
            if (Boolean.FALSE.equals(won)) {
                if (gameOverAction != null) gameOverAction.run();
                return;
            }
            if (enemyType == 1 && Boolean.TRUE.equals(won) && bossEndingAction != null) {
                bossEndingAction.accept(true);
                return;
            }

            buttonPanel.removeAll();
            buttonPanel.revalidate();
            buttonPanel.repaint();
            JButton finishButton = new JButton("Continue");
            buttonPanel.add(finishButton);
            finishButton.addActionListener(ev -> backToDungeon());
            buttonPanel.revalidate();
            buttonPanel.repaint();
        };

        Runnable checkEnemyDefeat = () -> {
            if (enemyHP[0] <= 0 && !battleEnded[0]) {
                enemyHP[0] = 0;
                battleEnded[0] = true;
                message[0] = "You Win!";
                messageLabel.setText(message[0]);
                updateHP.run();

                int rewardRoll = randomNumber(1, 100);
                int potionReward = 0;
                if (rewardRoll <= 50) {
                    potionReward = 1;
                } else if (rewardRoll <= 80) {
                    potionReward = 2;
                } else if (rewardRoll <= 90) {
                    potionReward = 3;
                }

                if (potionReward > 0) {
                    addInventoryItem("Healing Potion", potionReward);
                    JOptionPane.showMessageDialog(
                        fightPanel,
                        "Kamu memenangkan pertarungan!\n\n"
                            + "Reward: Healing Potion x" + potionReward
                            + "\nItem telah dimasukkan ke inventory.",
                        "Battle Reward",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                } else {
                    JOptionPane.showMessageDialog(
                        fightPanel,
                        "Kamu memenangkan pertarungan!\n\n"
                            + "Kali ini kamu belum mendapatkan Healing Potion.",
                        "Battle Reward",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                }
                finishBattle.accept(true);
            }
        };

        Runnable checkPlayerDefeat = () -> {
            if (playerCurrentHP[0] <= 0 && !battleEnded[0]) {
                playerCurrentHP[0] = 0;
                battleEnded[0] = true;
                message[0] = "You Lose!";
                messageLabel.setText(message[0]);
                updateHP.run();
                finishBattle.accept(false);
            }
        };

        java.util.function.BiConsumer<String, Integer> damagePlayer =
            (attackName, baseDamage) -> {
                int damage = Math.max(0, baseDamage);
                if (playerDefense[0]) {
                    damage = damage * 50 / 100;
                    playerDefense[0] = false;
                }
                if (enemyStrength[0]) {
                    damage = damage * 125 / 100;
                    enemyStrength[0] = false;
                }
                playerCurrentHP[0] = Math.max(0, playerCurrentHP[0] - damage);
                message[0] = finalEnemyName + " used " + attackName
                    + "! Damage: " + damage;
                updateHP.run();
                messageLabel.setText(message[0]);
                checkPlayerDefeat.run();
            };

        enemyTurn[0] = () -> {
            if (battleEnded[0] || enemyBusy[0]) return;
            enemyBusy[0] = true;

            Timer enemyTimer = new Timer(550, null);
            enemyTimer.addActionListener(e -> {
                enemyTimer.stop();
                if (battleEnded[0]) {
                    enemyBusy[0] = false;
                    return;
                }

                if (playerPoisonTurns[0] > 0) {
                    playerCurrentHP[0] = Math.max(
                        0, playerCurrentHP[0] - playerPoisonDamage[0]
                    );
                    playerPoisonTurns[0]--;
                    message[0] = "Poison deals " + playerPoisonDamage[0]
                        + " damage! Remaining turns: " + playerPoisonTurns[0];
                    updateHP.run();
                    messageLabel.setText(message[0]);
                    checkPlayerDefeat.run();
                    if (battleEnded[0]) {
                        enemyBusy[0] = false;
                        return;
                    }
                }

                int totalSkill = finalEnemySkills.length;
                int totalSupport = finalEnemySupport.length;
                int totalActions = totalSkill + totalSupport;

                int totalChance = 0;
                for (int chance : finalEnemyChanceDamage) totalChance += chance;
                for (int chance : finalEnemyChanceSupport) totalChance += chance;

                if (totalActions == 0 || totalChance <= 0) {
                    message[0] = finalEnemyName + " is waiting.";
                    messageLabel.setText(message[0]);
                    enemyBusy[0] = false;
                    showMainMenu[0].run();
                    return;
                }

                int roll = randomNumber(1, totalChance);
                int cumulativeChance = 0;
                int selectedAction = -1;

                for (int i = 0; i < totalSkill; i++) {
                    cumulativeChance += finalEnemyChanceDamage[i];
                    if (roll <= cumulativeChance) {
                        selectedAction = i;
                        break;
                    }
                }

                if (selectedAction == -1) {
                    for (int i = 0; i < totalSupport; i++) {
                        cumulativeChance += finalEnemyChanceSupport[i];
                        if (roll <= cumulativeChance) {
                            selectedAction = totalSkill + i;
                            break;
                        }
                    }
                }

                if (selectedAction < 0) {
                    enemyBusy[0] = false;
                    showMainMenu[0].run();
                    return;
                }

                if (selectedAction >= totalSkill) {
                    int supportIndex = selectedAction - totalSkill;
                    String support = finalEnemySupport[supportIndex];
                    float value = finalEnemySupportValue[supportIndex];

                    if (support.equals("Copy")) {
                        java.util.ArrayList<String> available = new java.util.ArrayList<>();
                        for (String skill : playerSkills) {
                            if (skill != null && !skill.trim().isEmpty()) {
                                available.add(skill);
                            }
                        }

                        String copiedSkill = available.isEmpty()
                            ? "Strike"
                            : available.get(randomNumber(0, available.size() - 1));
                        int copiedDamage = getSkillDamage(copiedSkill);
                        final String mimicName = copiedSkill;
                        final int mimicDamage = Math.max(0, (int)(copiedDamage * value / 100f));
                        animateAttack.accept(false, () -> {
                            damagePlayer.accept("Copied " + mimicName, mimicDamage);
                            enemyBusy[0] = false;
                            if (!battleEnded[0]) showMainMenu[0].run();
                        });
                        return;

                    } else if (support.equals("Heal")) {
                        int healAmount = (int)value;
                        enemyHP[0] = Math.min(finalMaxEnemy, enemyHP[0] + healAmount);
                        message[0] = finalEnemyName + " recovered " + healAmount + " HP!";

                    } else if (support.equals("Defense")) {
                        enemyDefense[0] = true;
                        message[0] = finalEnemyName + " used Defense. Next damage is reduced.";

                    } else if (support.equals("Poison")) {
                        playerPoisonTurns[0] = 2;
                        playerPoisonDamage[0] = (int)value;
                        message[0] = finalEnemyName + " poisoned you for 2 turns!";

                    } else if (support.equals("Weaken")) {
                        playerWeakenTurns[0] = 2;
                        message[0] = finalEnemyName + " weakened your attacks for 2 turns!";

                    } else if (support.equals("Strength") || support.equals("Strenght")) {
                        enemyStrength[0] = true;
                        message[0] = finalEnemyName + " increased its next attack by " + (int)value + "%.";

                    } else {
                        message[0] = finalEnemyName + " is waiting.";
                    }

                    updateHP.run();
                    messageLabel.setText(message[0]);
                    enemyBusy[0] = false;
                    if (!battleEnded[0]) showMainMenu[0].run();
                    return;
                }

                int skillIndex = selectedAction;
                String skill = finalEnemySkills[skillIndex];
                int damage = finalEnemyDamage[skillIndex];

                if (skill.equals("Critical")) {
                    damage = Math.max(damage, 30);
                } else if (skill.equals("Breach")) {
                    playerDefense[0] = false;
                    damage = Math.max(damage, 22);
                } else if (skill.equals("Double Strike")) {
                    damage = Math.max(damage, 12);
                } else if (skill.equals("Heavy Strike")) {
                    damage = Math.max(damage, 20);
                }

                if (playerWeakenTurns[0] > 0) {
                    playerWeakenTurns[0]--;
                }
                hittingSound = true;
                final int finalDamage = damage;
                animateAttack.accept(false, () -> {
                    damagePlayer.accept(skill, finalDamage);
                    enemyBusy[0] = false;
                    if (!battleEnded[0]) showMainMenu[0].run();
                });
            });
            enemyTimer.setRepeats(false);
            enemyTimer.start();
        };

        showMainMenu[0] = () -> {
            if (battleEnded[0]) return;
            alreadyPressed = false;
            buttonPanel.removeAll();
            messageLabel.setText(message[0]);

            JButton skillsButton = new JButton("Skills");
            JButton supportsButton = new JButton("Supports");
            JButton itemsButton = new JButton("Items");
            JButton recoveryButton = new JButton("Recovery Mana");
            JButton retreatButton = new JButton("Retreat");

            setFightHover(skillsButton, actionDescriptionLabel, message,
                "Skills: pilih serangan untuk memberikan damage kepada musuh.");
            setFightHover(supportsButton, actionDescriptionLabel, message,
                "Supports: gunakan buff, healing, atau efek khusus.");
            setFightHover(itemsButton, actionDescriptionLabel, message,
                "Items: gunakan item yang tersedia di inventory.");
            setFightHover(recoveryButton, actionDescriptionLabel, message,
                "Recovery Mana: jawab soal matematika untuk memulihkan 50% mana.");
            setFightHover(retreatButton, actionDescriptionLabel, message,
                "Retreat: keluar dari pertarungan tanpa mengalahkan musuh.");

            buttonPanel.add(skillsButton);
            buttonPanel.add(supportsButton);
            buttonPanel.add(itemsButton);
            buttonPanel.add(recoveryButton);
            buttonPanel.add(retreatButton);

            skillsButton.addActionListener(e -> {
                buttonPanel.removeAll();
                boolean foundSkill = false;

                for (String skill : playerSkills) {
                    if (skill == null || skill.trim().isEmpty()) continue;
                    foundSkill = true;
                    final String skillName = skill;
                    final int baseDamage = getSkillDamage(skillName);
                    final int manaCost = getSkillMana(skillName);

                    JButton skillButton = new JButton(skillName);
                    setFightHover(skillButton, actionDescriptionLabel, message,
                        skillName + " | Damage: " + baseDamage
                        + " | Mana Cost: " + manaCost
                        + " | Effect: menyerang satu musuh.");

                    skillButton.addActionListener(ev -> {
                        if(alreadyPressed) return;
                        if (battleEnded[0] || enemyBusy[0]) return;
                        if (playerMana < manaCost) {
                            JOptionPane.showMessageDialog(fightPanel,
                                "Mana tidak cukup!", "Warning",
                                JOptionPane.WARNING_MESSAGE);
                            return;
                        }

                        playerMana -= manaCost;
                        int damage = baseDamage;
                        if (playerWeakenTurns[0] > 0) {
                            damage = damage * 75 / 100;
                            playerWeakenTurns[0]--;
                        }
                        if (playerStrength[0]) {
                            damage = damage * 125 / 100;
                            playerStrength[0] = false;
                        }
                        if (enemyDefense[0]) {
                            damage = damage * 50 / 100;
                            enemyDefense[0] = false;
                        }
                        hittingSound = true;
                        final int finalDamage = damage;
                        message[0] = "Player used " + skillName + "...";
                        messageLabel.setText(message[0]);
                        alreadyPressed = true;
                        updateHP.run();

                        animateAttack.accept(true, () -> {
                            enemyHP[0] = Math.max(0, enemyHP[0] - finalDamage);
                            message[0] = "Player used " + skillName
                                + "! Damage: " + finalDamage;
                            updateHP.run();
                            messageLabel.setText(message[0]);
                            checkEnemyDefeat.run();
                            if (!battleEnded[0]) enemyTurn[0].run();
                        });
                    });
                    buttonPanel.add(skillButton);
                }

                if (!foundSkill) {
                    JLabel emptyLabel = new JLabel("No Skills Available");
                    emptyLabel.setForeground(Color.WHITE);
                    buttonPanel.add(emptyLabel);
                }

                JButton backButton = new JButton("Back");
                buttonPanel.add(backButton);
                backButton.addActionListener(ev -> showMainMenu[0].run());
                buttonPanel.revalidate();
                buttonPanel.repaint();
            });

            supportsButton.addActionListener(e -> {
                buttonPanel.removeAll();
                boolean foundSupport = false;

                for (String support : playerSupports) {
                    if (support == null || support.trim().isEmpty()) continue;
                    foundSupport = true;
                    final String supportName = support;
                    int manaCost = 0;
                    String description = "";
                    if (supportName.equals("Defense")) {
                        manaCost = 15;
                        description = "Defense | Mana: 15 | Effect: mengurangi 50% damage serangan musuh berikutnya.";
                    } else if (supportName.equals("Healing")) {
                        manaCost = 30;
                        description = "Healing | Mana: 30 | Effect: memulihkan 25 HP.";
                    } else if (supportName.equals("Magic")) {
                        manaCost = 40;
                        description = "Magic | Mana: 40 | Effect: mengurangi 25% HP musuh saat ini.";
                    } else if (supportName.equals("Strength")) {
                        manaCost = 20;
                        description = "Strength | Mana: 20 | Effect: meningkatkan damage serangan berikutnya sebesar 25%.";
                    }

                    final int cost = manaCost;
                    JButton supportButton = new JButton(supportName);
                    setFightHover(supportButton, actionDescriptionLabel, message, description);

                    supportButton.addActionListener(ev -> {
                        if(alreadyPressed) return;
                        if (battleEnded[0] || enemyBusy[0]) return;
                        if (playerMana < cost) {
                            JOptionPane.showMessageDialog(fightPanel,
                                "Mana tidak cukup!", "Warning",
                                JOptionPane.WARNING_MESSAGE);
                            return;
                        }

                        playerMana -= cost;
                        if (supportName.equals("Defense")) {
                            playerDefense[0] = true;
                            message[0] = "Player used Defense! Next damage reduced by 50%.";
                        } else if (supportName.equals("Healing")) {
                            playerCurrentHP[0] = Math.min(
                                PLAYER_MAX_HP, playerCurrentHP[0] + 25
                            );
                            message[0] = "Player used Healing! Recovered 25 HP.";
                        } else if (supportName.equals("Magic")) {
                            int magicDamage = Math.max(1, enemyHP[0] * 25 / 100);
                            enemyHP[0] = Math.max(0, enemyHP[0] - magicDamage);
                            message[0] = "Player used Magic! Damage: " + magicDamage;
                        } else if (supportName.equals("Strength")) {
                            playerStrength[0] = true;
                            message[0] = "Player used Strength! Next attack +25% damage.";
                        }

                        updateHP.run();
                        messageLabel.setText(message[0]);
                        checkEnemyDefeat.run();
                        if (!battleEnded[0]) enemyTurn[0].run();
                        alreadyPressed = true;
                    });
                    buttonPanel.add(supportButton);
                }

                if (!foundSupport) {
                    JLabel emptyLabel = new JLabel("No Supports Available");
                    emptyLabel.setForeground(Color.WHITE);
                    buttonPanel.add(emptyLabel);
                }

                JButton backButton = new JButton("Back");
                buttonPanel.add(backButton);
                backButton.addActionListener(ev -> showMainMenu[0].run());
                buttonPanel.revalidate();
                buttonPanel.repaint();
            });

            itemsButton.addActionListener(e -> {
                buttonPanel.removeAll();
                boolean foundItem = false;

                for (int i = 0; i < playerItems.length; i++) {
                    if (playerItems[i][0] == null || playerItems[i][0].isEmpty()) continue;
                    int quantity;
                    try {
                        quantity = Integer.parseInt(playerItems[i][1]);
                    } catch (Exception ex) {
                        quantity = 0;
                    }
                    if (quantity <= 0) continue;

                    foundItem = true;
                    final int itemIndex = i;
                    final String itemName = playerItems[i][0];
                    JButton itemButton = new JButton(itemName + " x" + quantity);

                    String itemDescription;
                    if (itemName.equals("Healing Potion")) {
                        itemDescription = "Healing Potion | Effect: memulihkan 20 HP | Mana Cost: 0.";
                    } else if (itemName.equals("Purify Potion")) {
                        itemDescription = "Purify Potion | Effect: menghapus efek poison dan weaken | Mana Cost: 0.";
                    } else if (itemName.equals("Strength Potion")) {
                        itemDescription = "Strength Potion | Effect: meningkatkan damage serangan berikutnya 25% | Mana Cost: 0.";
                    } else {
                        itemDescription = itemName + " | Effect: gunakan item.";
                    }
                    setFightHover(itemButton, actionDescriptionLabel, message, itemDescription);

                    itemButton.addActionListener(ev -> {
                        if(alreadyPressed) return;
                        if (battleEnded[0] || enemyBusy[0]) return;
                        if (itemName.equals("Healing Potion")) {
                            playerCurrentHP[0] = Math.min(
                                PLAYER_MAX_HP, playerCurrentHP[0] + 20
                            );
                            message[0] = "Player used Healing Potion! Recovered 20 HP.";
                        } else if (itemName.equals("Purify Potion")) {
                            playerPoisonTurns[0] = 0;
                            playerWeakenTurns[0] = 0;
                            message[0] = "Player used Purify Potion! Negative effects removed.";
                        } else if (itemName.equals("Strength Potion")) {
                            playerStrength[0] = true;
                            message[0] = "Player used Strength Potion! Next attack +25% damage.";
                        } else {
                            message[0] = "Player used " + itemName + ".";
                        }

                        try {
                            int count = Integer.parseInt(playerItems[itemIndex][1]);
                            playerItems[itemIndex][1] = String.valueOf(Math.max(0, count - 1));
                        } catch (Exception ex) {
                            playerItems[itemIndex][1] = "0";
                        }

                        updateHP.run();
                        messageLabel.setText(message[0]);
                        enemyTurn[0].run();
                        alreadyPressed = true;
                    });
                    buttonPanel.add(itemButton);
                }

                if (!foundItem) {
                    JLabel emptyLabel = new JLabel("No Items Available");
                    emptyLabel.setForeground(Color.WHITE);
                    buttonPanel.add(emptyLabel);
                }

                JButton backButton = new JButton("Back");
                buttonPanel.add(backButton);
                backButton.addActionListener(ev -> showMainMenu[0].run());
                buttonPanel.revalidate();
                buttonPanel.repaint();
            });

            recoveryButton.addActionListener(e -> {
                if(alreadyPressed) return;
                if (battleEnded[0] || enemyBusy[0]) return;
                if (playerMana >= PLAYER_MAX_MANA) {
                    message[0] = "Mana sudah penuh!";
                    messageLabel.setText(message[0]);
                    return;
                }

                boolean correct = showManaQuestion();
                if (correct) {
                    playerMana = Math.min(
                        PLAYER_MAX_MANA, playerMana + PLAYER_MAX_MANA * 50 / 100
                    );
                    message[0] = "Correct! Mana recovered by 50.";
                } else {
                    message[0] = "Wrong answer! No mana recovered.";
                }

                updateHP.run();
                messageLabel.setText(message[0]);
                enemyTurn[0].run();
                alreadyPressed = true;
            });

            retreatButton.addActionListener(e -> {
                if(enemyType == 1){
                    message[0] = "You failed to escape from the battle.";
                    messageLabel.setText(message[0]);
                    return;
                }
                if(alreadyPressed) return;
                if (battleEnded[0] || enemyBusy[0]) return;

                int retreatDamage = 20;
                playerCurrentHP[0] = Math.max(0, playerCurrentHP[0] - retreatDamage);
                updateHP.run();
                battleEnded[0] = true;

                if (playerCurrentHP[0] <= 0) {
                    message[0] = "Retreat failed! HP reached 0. GAME OVER!";
                    messageLabel.setText(message[0]);
                    finishBattle.accept(false);
                } else {
                    message[0] = "You escaped, but lost " + retreatDamage
                        + " HP. Remaining HP: " + playerCurrentHP[0] + ".";
                    messageLabel.setText(message[0]);
                    finishBattle.accept(null);
                }
                alreadyPressed = true;
            });

            buttonPanel.revalidate();
            buttonPanel.repaint();
        };

        showMainMenu[0].run();
        fightPanel.add(battlePanel, BorderLayout.CENTER);
        fightPanel.revalidate();
        fightPanel.repaint();
    }

    // ==========================================
    // CHALLENGE 5: LOCK COMBINATION (4 DIGIT, 6 BARIS TEBAKAN, INPUT LANGSUNG DI KOTAK)
    // ==========================================
    static void playLockCombinationPuzzle(JPanel panel) {
        lastMinigameSuccess = false;
        panel.removeAll();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBackground(new Color(13, 10, 28));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        final String difficulty = currentDifficulty[0];
        final int codeLength = difficulty.equals("SD") ? 3 : (difficulty.equals("SMP") ? 4 : 5);
        final int maxAttempts = difficulty.equals("SD") ? 10 : (difficulty.equals("SMP") ? 8 : 6);

        // Panjang kode disesuaikan dengan tingkat pendidikan: SD 3 digit, SMP 4 digit, SMA 5 digit.
        final int[] secretDigits = new int[codeLength];
        for (int i = 0; i < codeLength; i++) {
            secretDigits[i] = randomNumber(0, 9);
        }

        final int[] currentAttempt = {0};
        final boolean[] isFinished = {false};

        final Color dungeonPanelBg = new Color(24, 18, 48);
        final Color dungeonGoldBorder = new Color(212, 168, 83);
        final Color dungeonGoldText = new Color(255, 224, 140);
        final Color slotDefaultBg = new Color(33, 27, 62);
        final Color slotActiveBg = new Color(49, 40, 92);
        final Color colorGreen = new Color(22, 128, 61);   // Hijau: letak & angka benar
        final Color colorYellow = new Color(180, 130, 14); // Kuning: letak salah & angka benar
        final Color colorBlack = new Color(18, 18, 22);    // Hitam: letak & angka salah

        // HEADER ATAS
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(dungeonPanelBg);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(dungeonGoldBorder, 2),
            BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));

        JLabel titleLbl = new JLabel("🔐 QUEST 5: LOCK COMBINATION — Angka antar kotak bisa sama");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 18));
        titleLbl.setForeground(dungeonGoldText);

        JLabel attemptLbl = new JLabel("KESEMPATAN: 6 / 6 BARIS");
        attemptLbl.setFont(new Font("Arial", Font.BOLD, 16));
        attemptLbl.setForeground(new Color(125, 211, 252));

        topBar.add(titleLbl, BorderLayout.WEST);
        topBar.add(attemptLbl, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // AREA TENGAH: INSTRUKSI WARNA + PAPAN GEMBOK 6 BARIS x codeLength DIGIT (INPUT LANGSUNG DI KOTAK)
        JPanel centerArea = new JPanel(new BorderLayout(0, 10));
        centerArea.setBackground(new Color(18, 14, 38));
        centerArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(dungeonGoldBorder, 2),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        // Panel Legenda Petunjuk Warna (Hijau, Kuning, Hitam)
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 4));
        legendPanel.setOpaque(false);

        JLabel greenLegend = new JLabel("  HIJAU = Letak & Angka Benar  ");
        greenLegend.setOpaque(true);
        greenLegend.setBackground(colorGreen);
        greenLegend.setForeground(Color.WHITE);
        greenLegend.setFont(new Font("Arial", Font.BOLD, 13));
        greenLegend.setBorder(BorderFactory.createLineBorder(new Color(74, 222, 128), 1));

        JLabel yellowLegend = new JLabel("  KUNING = Letak Salah, Angka Benar  ");
        yellowLegend.setOpaque(true);
        yellowLegend.setBackground(colorYellow);
        yellowLegend.setForeground(Color.WHITE);
        yellowLegend.setFont(new Font("Arial", Font.BOLD, 13));
        yellowLegend.setBorder(BorderFactory.createLineBorder(new Color(250, 204, 21), 1));

        JLabel blackLegend = new JLabel("  HITAM = Letak & Angka Salah  ");
        blackLegend.setOpaque(true);
        blackLegend.setBackground(colorBlack);
        blackLegend.setForeground(new Color(203, 213, 225));
        blackLegend.setFont(new Font("Arial", Font.BOLD, 13));
        blackLegend.setBorder(BorderFactory.createLineBorder(new Color(100, 116, 139), 1));

        legendPanel.add(greenLegend);
        legendPanel.add(yellowLegend);
        legendPanel.add(blackLegend);

        JLabel noteDigits = new JLabel("Petunjuk: Angka antar kotak bisa sama (0–9). Ketik angka langsung di dalam " + codeLength + " kotak aktif lalu tekan Enter!", SwingConstants.CENTER);
        noteDigits.setFont(new Font("Arial", Font.BOLD, 14));
        noteDigits.setForeground(new Color(254, 240, 138));

        JPanel topGuideWrapper = new JPanel(new GridLayout(2, 1, 0, 4));
        topGuideWrapper.setOpaque(false);
        topGuideWrapper.add(legendPanel);
        topGuideWrapper.add(noteDigits);
        centerArea.add(topGuideWrapper, BorderLayout.NORTH);

        // Grid 6 Baris x codeLength Kotak Input Langsung di Tengah
        JPanel lockBoardWrapper = new JPanel(new GridBagLayout());
        lockBoardWrapper.setOpaque(false);

        JPanel lockGrid = new JPanel(new GridLayout(maxAttempts, codeLength + 1, 10, 8));
        lockGrid.setOpaque(false);

        final JTextField[][] digitFields = new JTextField[maxAttempts][codeLength];
        final JLabel[] rowTagLabels = new JLabel[maxAttempts];

        // Panel Tombol Bawah
        JPanel bottomInputBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 10));
        bottomInputBar.setBackground(dungeonPanelBg);
        bottomInputBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(dungeonGoldBorder, 2),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));

        JLabel helperPrompt = new JLabel("Ketik langsung di kotak aktif di atas, lalu tekan Enter atau klik tombol di samping:");
        helperPrompt.setFont(new Font("Arial", Font.PLAIN, 14));
        helperPrompt.setForeground(new Color(226, 232, 240));

        final JButton submitBtn = new JButton("Buka Gembok");
        submitBtn.setFont(new Font("Arial", Font.BOLD, 16));
        submitBtn.setBackground(new Color(212, 168, 83));
        submitBtn.setForeground(new Color(18, 14, 38));
        submitBtn.setFocusPainted(false);

        bottomInputBar.add(helperPrompt);
        bottomInputBar.add(submitBtn);

        for (int r = 0; r < maxAttempts; r++) {
            final int rowIdx = r;
            JLabel rowLabel = new JLabel("Baris " + (r + 1), SwingConstants.RIGHT);
            rowLabel.setFont(new Font("Arial", Font.BOLD, 14));
            rowLabel.setForeground(r == 0 ? dungeonGoldText : new Color(148, 163, 184));
            rowTagLabels[r] = rowLabel;
            lockGrid.add(rowLabel);

            for (int c = 0; c < codeLength; c++) {
                final int colIdx = c;
                JTextField cell = new JTextField(r == 0 ? "" : "?");
                cell.setPreferredSize(new Dimension(60, 58));
                cell.setFont(new Font("Arial", Font.BOLD, 26));
                cell.setHorizontalAlignment(JTextField.CENTER);
                cell.setOpaque(true);
                cell.setCaretColor(Color.WHITE);
                cell.setEditable(r == 0);
                cell.setFocusable(r == 0);
                cell.setBackground(r == 0 ? slotActiveBg : slotDefaultBg);
                cell.setForeground(r == 0 ? Color.WHITE : new Color(148, 163, 184));
                cell.setBorder(BorderFactory.createLineBorder(
                    r == 0 ? new Color(56, 189, 248) : dungeonGoldBorder,
                    r == 0 ? 3 : 2
                ));

                cell.addKeyListener(new KeyAdapter() {
                    @Override
                    public void keyTyped(KeyEvent e) {
                        if (!cell.isEditable() || isFinished[0]) {
                            e.consume();
                            return;
                        }
                        char ch = e.getKeyChar();
                        if (ch >= '0' && ch <= '9') {
                            e.consume();
                            cell.setText(String.valueOf(ch));
                            if (colIdx < codeLength - 1) {
                                digitFields[rowIdx][colIdx + 1].requestFocusInWindow();
                            }
                        } else if (ch != KeyEvent.VK_BACK_SPACE && ch != KeyEvent.VK_DELETE && ch != KeyEvent.VK_ENTER) {
                            e.consume();
                        }
                    }

                    @Override
                    public void keyPressed(KeyEvent e) {
                        if (!cell.isEditable() || isFinished[0]) return;
                        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                            submitBtn.doClick();
                        } else if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                            if (cell.getText().isEmpty() && colIdx > 0) {
                                digitFields[rowIdx][colIdx - 1].setText("");
                                digitFields[rowIdx][colIdx - 1].requestFocusInWindow();
                            } else {
                                cell.setText("");
                            }
                        } else if (e.getKeyCode() == KeyEvent.VK_LEFT && colIdx > 0) {
                            digitFields[rowIdx][colIdx - 1].requestFocusInWindow();
                        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT && colIdx < codeLength - 1) {
                            digitFields[rowIdx][colIdx + 1].requestFocusInWindow();
                        }
                    }
                });

                digitFields[r][c] = cell;
                lockGrid.add(cell);
            }
        }

        lockBoardWrapper.add(lockGrid);
        centerArea.add(lockBoardWrapper, BorderLayout.CENTER);
        panel.add(centerArea, BorderLayout.CENTER);
        panel.add(bottomInputBar, BorderLayout.SOUTH);

        submitBtn.addActionListener(e -> {
            if (isFinished[0]) return;
            int row = currentAttempt[0];
            int[] guessDigits = new int[codeLength];

            for (int c = 0; c < codeLength; c++) {
                String txt = digitFields[row][c].getText().trim();
                if (txt.length() != 1 || txt.charAt(0) < '0' || txt.charAt(0) > '9') {
                    JOptionPane.showMessageDialog(
                        panel,
                        "Isi keempat kotak pada Baris " + (row + 1) + " dengan angka 0–9 terlebih dahulu!",
                        "Kotak Belum Lengkap",
                        JOptionPane.WARNING_MESSAGE
                    );
                    digitFields[row][c].requestFocusInWindow();
                    return;
                }
                guessDigits[c] = txt.charAt(0) - '0';
            }

            // 0 = Hitam (salah), 1 = Kuning (angka benar, letak salah), 2 = Hijau (angka & letak benar)
            int[] cellStatus = new int[codeLength];
            boolean[] secretMatched = new boolean[codeLength];
            boolean[] guessMatched = new boolean[codeLength];
            int exactMatches = 0;

            // Tahap 1: Cek Hijau (letak dan angka benar)
            for (int i = 0; i < codeLength; i++) {
                if (guessDigits[i] == secretDigits[i]) {
                    cellStatus[i] = 2;
                    secretMatched[i] = true;
                    guessMatched[i] = true;
                    exactMatches++;
                }
            }

            // Tahap 2: Cek Kuning (angka benar, letak salah)
            for (int i = 0; i < codeLength; i++) {
                if (guessMatched[i]) continue;
                for (int j = 0; j < codeLength; j++) {
                    if (!secretMatched[j] && guessDigits[i] == secretDigits[j]) {
                        cellStatus[i] = 1;
                        secretMatched[j] = true;
                        break;
                    }
                }
            }

            // Kunci baris saat ini dan beri warna Hijau / Kuning / Hitam
            for (int c = 0; c < codeLength; c++) {
                digitFields[row][c].setEditable(false);
                digitFields[row][c].setFocusable(false);
                digitFields[row][c].setText(String.valueOf(guessDigits[c]));
                digitFields[row][c].setForeground(Color.WHITE);
                if (cellStatus[c] == 2) {
                    digitFields[row][c].setBackground(colorGreen);
                    digitFields[row][c].setBorder(BorderFactory.createLineBorder(new Color(74, 222, 128), 3));
                } else if (cellStatus[c] == 1) {
                    digitFields[row][c].setBackground(colorYellow);
                    digitFields[row][c].setBorder(BorderFactory.createLineBorder(new Color(250, 204, 21), 3));
                } else {
                    digitFields[row][c].setBackground(colorBlack);
                    digitFields[row][c].setBorder(BorderFactory.createLineBorder(new Color(71, 85, 105), 2));
                }
            }
            rowTagLabels[row].setForeground(new Color(148, 163, 184));

            currentAttempt[0]++;
            String secretStr = "";
            for (int i = 0; i < codeLength; i++) {
                secretStr += secretDigits[i];
            }

            if (exactMatches == codeLength) {
                isFinished[0] = true;
                attemptLbl.setText("GEMBOK TERBUKA!");
                JOptionPane.showMessageDialog(
                    panel,
                    "Luar biasa! Kode gembok [" + secretStr + "] berhasil ditebak pada baris ke-" + currentAttempt[0] + "!",
                    "Quest 5 Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
                );
                finishMinigame(true, "Lock Combination berhasil dibuka!");
            } else if (currentAttempt[0] >= maxAttempts) {
                isFinished[0] = true;
                attemptLbl.setText("KESEMPATAN HABIS (6/6 BARIS)");
                handleChallengeFailure(panel, 4, "6 slot tebakan sudah penuh! Kode gembok yang benar adalah: " + secretStr + ".");
            } else {
                int nextRow = currentAttempt[0];
                int rem = maxAttempts - nextRow;
                attemptLbl.setText("KESEMPATAN: " + rem + " / 6 BARIS");
                rowTagLabels[nextRow].setForeground(dungeonGoldText);
                for (int c = 0; c < codeLength; c++) {
                    digitFields[nextRow][c].setText("");
                    digitFields[nextRow][c].setEditable(true);
                    digitFields[nextRow][c].setFocusable(true);
                    digitFields[nextRow][c].setBackground(slotActiveBg);
                    digitFields[nextRow][c].setForeground(Color.WHITE);
                    digitFields[nextRow][c].setBorder(BorderFactory.createLineBorder(new Color(56, 189, 248), 3));
                }
                digitFields[nextRow][0].requestFocusInWindow();
            }
        });

        panel.revalidate();
        panel.repaint();
        SwingUtilities.invokeLater(() -> digitFields[0][0].requestFocusInWindow());
    }

    static Clip bgm;
    static Clip explorationBgm;

    static void playMusic() {
        stopMusic();
        try {
            File musicFile = new File("src/element/HomeSong.wav");
            AudioInputStream audio = AudioSystem.getAudioInputStream(musicFile);
            bgm = AudioSystem.getClip();
            bgm.open(audio);
            if (bgm.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl volume = (FloatControl) bgm.getControl(FloatControl.Type.MASTER_GAIN);
                volume.setValue(0f);
            }
            bgm.loop(Clip.LOOP_CONTINUOUSLY);
            bgm.start();
        } catch (Exception e) {
            System.out.println("Music error: " + e.getMessage());
        }
    }

    static void stopMusic() {
        if (bgm != null) {
            try {
                bgm.stop();
                bgm.close();
            } catch (Exception ex) {}
            bgm = null;
        }
    }

    static void playExplorationMusic() {
        stopExplorationMusic();
        try {
            File musicFile = new File("src/element/explorationSong.wav");
            AudioInputStream audio = AudioSystem.getAudioInputStream(musicFile);
            explorationBgm = AudioSystem.getClip();
            explorationBgm.open(audio);
            if (explorationBgm.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl volume = (FloatControl) explorationBgm.getControl(FloatControl.Type.MASTER_GAIN);
                volume.setValue(-5.0f);  // -10 dB = lebih pelan
            }
            explorationBgm.loop(Clip.LOOP_CONTINUOUSLY);
            explorationBgm.start();
        } catch (Exception e) {
            System.out.println("Exploration Music Error: " + e.getMessage());
        }
    }

    static void stopExplorationMusic() {
        if (explorationBgm != null) {
            try {
                explorationBgm.stop();
                explorationBgm.close();
            } catch (Exception ex) {}
            explorationBgm = null;
        }
    }

    // ==========================================
    // LOAD TILED MAP (.tmj) AND TILESET
    // ==========================================

    static int[][] loadTiledMap(String mapPath) throws IOException {
        String json = java.nio.file.Files.readString(
            java.nio.file.Paths.get(mapPath)
        );

        int width = getJsonNumber(json, "\"width\"");
        int height = getJsonNumber(json, "\"height\"");

        java.util.regex.Pattern dataPattern =
            java.util.regex.Pattern.compile(
                "\"data\"\\s*:\\s*\\[(.*?)\\]",
                java.util.regex.Pattern.DOTALL
            );

        java.util.regex.Matcher dataMatcher =
            dataPattern.matcher(json);

        if (!dataMatcher.find()) {
            throw new IOException("Data tile tidak ditemukan di Map.tmj");
        }

        String dataText = dataMatcher.group(1);

        java.util.regex.Matcher numberMatcher =
            java.util.regex.Pattern.compile("-?\\d+").matcher(dataText);

        int[][] result = new int[height][width];
        int index = 0;

        while (numberMatcher.find()) {
            if (index >= width * height) {
                break;
            }

            int row = index / width;
            int col = index % width;

            result[row][col] = Integer.parseInt(numberMatcher.group());
            index++;
        }

        if (index != width * height) {
            throw new IOException(
                "Jumlah tile tidak sesuai. Ditemukan " + index
                + ", seharusnya " + (width * height)
            );
        }

        return result;
    }

    static int getFirstGid(String mapPath) throws IOException {
        String json = java.nio.file.Files.readString(
            java.nio.file.Paths.get(mapPath)
        );

        return getJsonNumber(json, "\"firstgid\"");
    }

    static int getJsonNumber(String json, String key) throws IOException {
        java.util.regex.Pattern pattern =
            java.util.regex.Pattern.compile(
                key + "\\s*:\\s*(\\d+)"
            );

        java.util.regex.Matcher matcher = pattern.matcher(json);

        if (!matcher.find()) {
            throw new IOException("Properti " + key + " tidak ditemukan.");
        }

        return Integer.parseInt(matcher.group(1));
    }

    static boolean isBlocked(int gid) {
        return gid == 279 || gid == 307;
    }

    static boolean isWalkable(int gid) {
        return gid != 0 && !isBlocked(gid);
    }

    static BufferedImage scaleImage(BufferedImage source, int width, int height) {
        BufferedImage scaled = new BufferedImage(
            width,
            height,
            BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2 = scaled.createGraphics();
        g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
        );
        g2.drawImage(source, 0, 0, width, height, null);
        g2.dispose();

        return scaled;
    }

    static int[] findSpawn(int[][] map) {
        int startCol = map[0].length / 2;

        for (int row = map.length - 1; row >= 0; row--) {
            for (int offset = 0; offset < map[0].length; offset++) {
                int left = startCol - offset;
                int right = startCol + offset;

                if (left >= 0 && isWalkable(map[row][left])) {
                    return new int[] { row, left };
                }

                if (right < map[0].length && right != left
                        && isWalkable(map[row][right])) {
                    return new int[] { row, right };
                }
            }
        }

        return new int[] { map.length / 2, map[0].length / 2 };
    }


    // ==========================================
    // RANDOMIZE CRYSTAL LOCATIONS
    // ==========================================

    static void randomizeCrystalLocations(int[][] map, int keepCount) {
        java.util.ArrayList<int[]> locations = new java.util.ArrayList<>();

        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[0].length; col++) {
                if (map[row][col] == 163) {
                    locations.add(new int[] { row, col });
                }
            }
        }

        java.util.Collections.shuffle(locations, new java.util.Random());

        for (int i = keepCount; i < locations.size(); i++) {
            int row = locations.get(i)[0];
            int col = locations.get(i)[1];
            map[row][col] = 97;
        }
    }

    // ==========================================
    // CHARACTER SPRITESHEET
    // ==========================================

    static BufferedImage extractCharacterFrame(BufferedImage sheet, int col, int row) {
        final int frameWidth = 32;
        final int frameHeight = 32;
        final int sourceX = col * frameWidth;
        final int sourceY = row * frameHeight;

        if (sourceX < 0 || sourceY < 0
                || sourceX + frameWidth > sheet.getWidth()
                || sourceY + frameHeight > sheet.getHeight()) {
            throw new IllegalArgumentException("Koordinat frame di luar spritesheet.");
        }

        BufferedImage frame = new BufferedImage(
            frameWidth, frameHeight, BufferedImage.TYPE_INT_ARGB
        );
        Graphics2D g2 = frame.createGraphics();
        g2.drawImage(
            sheet,
            0, 0, frameWidth, frameHeight,
            sourceX, sourceY, sourceX + frameWidth, sourceY + frameHeight,
            null
        );
        g2.dispose();
        return frame;
    }


    // ==========================================
    // MINIGAME HELPERS
    // ==========================================

    static JLabel createGameTitle(String text) {
        JLabel title = new JLabel(text);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.LEFT);
        title.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        return title;
    }

    static JPanel createCenterContent() {
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(new Color(25, 25, 35));
        center.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        return center;
    }

    static JLabel createWhiteLabel(String text, int fontSize) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.PLAIN, fontSize));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    static String formatNumber(double v) {
        if (v == Math.floor(v) && !Double.isInfinite(v) && Math.abs(v) < 1e9) {
            return String.valueOf((int)v);
        }
        return String.format("%.1f", v);
    }

    static void finishMinigame(boolean success, String detailMessage) {
        lastMinigameSuccess = success;
        minigameResultMessage = detailMessage;
        backToDungeon();
    }

    static void handleChallengeFailure(JPanel panel, int challengeNum, String failDetailMessage) {
        String[] options = {"Try Again", "Try Again Later"};
        int choice = JOptionPane.showOptionDialog(
            panel,
            failDetailMessage + "\n\nApakah kamu ingin mencoba lagi sekarang dengan soal baru atau nanti?",
            "Quest Gagal",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE,
            null,
            options,
            options[0]
        );

        if (choice == JOptionPane.YES_OPTION) {
            callChallenge(challengeNum);
        } else {
            finishMinigame(false, failDetailMessage);
        }
    }

    // ==========================================
    // CHALLENGE 1: DOMINO BRIDGE (PROSEDURAL / NON-OOP)
    // ==========================================
    static String[] buildDominoExpression(int target, String difficulty) {
        if (difficulty.equals("SD")) {
            // SD: penjumlahan, pengurangan, perkalian kecil, dan pembagian hasil bulat.
            int opType = randomNumber(1, 4);
            if (opType == 1) {
                int a = randomNumber(1, Math.max(2, target - 1));
                int b = target - a;
                return new String[]{a + " + " + b, String.valueOf(target)};
            } else if (opType == 2) {
                int b = randomNumber(1, 5);
                return new String[]{(target + b) + " - " + b, String.valueOf(target)};
            } else if (opType == 3) {
                int factor = 1;
                for (int f = 2; f <= Math.sqrt(Math.abs(target)); f++) {
                    if (target % f == 0) { factor = f; break; }
                }
                if (factor > 1) {
                    return new String[]{factor + " × " + (target / factor), String.valueOf(target)};
                }
                int divisor = randomNumber(2, 5);
                return new String[]{(target * divisor) + " / " + divisor, String.valueOf(target)};
            } else {
                int divisor = randomNumber(2, 5);
                return new String[]{(target * divisor) + " / " + divisor, String.valueOf(target)};
            }
        } else if (difficulty.equals("SMP")) {
            // SMP: persamaan linear satu variabel dengan koefisien dan konstanta sedang.
            char varName = (randomNumber(0, 1) == 0) ? 'x' : 'y';
            int coeff = randomNumber(2, 8);
            int constant = randomNumber(5, 25);
            boolean isPlus = randomNumber(0, 1) == 0;
            int rhs = isPlus ? (coeff * target + constant) : (coeff * target - constant);
            String eq = coeff + "" + varName + (isPlus ? " + " : " - ") + constant
                    + " = " + rhs + " (" + varName + " = ?)";
            return new String[]{eq, String.valueOf(target)};
        } else {
            // SMA: trigonometri dengan nilai sudut istimewa dan sudut pendekatan.
            int pattern = randomNumber(1, 6);
            if (pattern == 1) {
                int mult = randomNumber(1, 10) * 2;
                int diff = target - mult / 2;
                return new String[]{mult + "·sin 30°" + (diff == 0 ? "" : (diff > 0 ? " + " + diff : " - " + (-diff))), String.valueOf(target)};
            } else if (pattern == 2) {
                int mult = randomNumber(1, 10) * 2;
                int diff = target - mult / 2;
                return new String[]{mult + "·cos 60°" + (diff == 0 ? "" : (diff > 0 ? " + " + diff : " - " + (-diff))), String.valueOf(target)};
            } else if (pattern == 3) {
                int mult = randomNumber(1, 10);
                int diff = target - mult;
                return new String[]{mult + "·tan 45°" + (diff == 0 ? "" : (diff > 0 ? " + " + diff : " - " + (-diff))), String.valueOf(target)};
            } else if (pattern == 4) {
                int mult = randomNumber(1, 5) * 5;
                int diff = target - (mult * 3 / 5);
                return new String[]{mult + "·sin 37°" + (diff == 0 ? "" : (diff > 0 ? " + " + diff : " - " + (-diff))), String.valueOf(target)};
            } else if (pattern == 5) {
                int mult = randomNumber(1, 5) * 5;
                int diff = target - (mult * 4 / 5);
                return new String[]{mult + "·cos 37°" + (diff == 0 ? "" : (diff > 0 ? " + " + diff : " - " + (-diff))), String.valueOf(target)};
            } else {
                int mult = randomNumber(1, 5) * 4;
                int diff = target - (mult * 3 / 4);
                return new String[]{mult + "·tan 37°" + (diff == 0 ? "" : (diff > 0 ? " + " + diff : " - " + (-diff))), String.valueOf(target)};
            }
        }
    }

    static int randomDominoValue(String difficulty) {
        if (difficulty.equals("SD")) {
            return randomNumber(2, 10);
        } else if (difficulty.equals("SMP")) {
            return randomNumber(5, 25);
        } else {
            return randomNumber(10, 50);
        }
    }

    static void playDominoBridge(JPanel panel) {
        lastMinigameSuccess = false;
        panel.removeAll();
        panel.setLayout(new BorderLayout(8, 8));
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        final int totalCards = 15;
        final int missingCards = 10;
        final String difficulty = currentDifficulty[0];

        // 5 kartu tetap diacak posisinya secara random dari 15 slot jalur S
        final int[] allIndices = new int[totalCards];
        for (int i = 0; i < totalCards; i++) {
            allIndices[i] = i;
        }
        for (int i = totalCards - 1; i > 0; i--) {
            int j = randomNumber(0, i);
            int tmp = allIndices[i];
            allIndices[i] = allIndices[j];
            allIndices[j] = tmp;
        }
        final int[] fixedPositions = new int[totalCards - missingCards];
        final boolean[] isFixedSlot = new boolean[totalCards];
        for (int i = 0; i < fixedPositions.length; i++) {
            fixedPositions[i] = allIndices[i];
            isFixedSlot[fixedPositions[i]] = true;
        }

        // Data paralel tanpa OOP (1 kartu = 2 sisi terpisah: sisi masuk operasi & sisi keluar angka baru)
        final int[] entryExpectedVal = new int[totalCards];
        final int[] exitNumberVal = new int[totalCards];
        final String[] entryText = new String[totalCards];
        final String[] exitText = new String[totalCards];

        // Nilai domino diacak melalui cabang difficulty agar rentangnya selalu sesuai level.
        int prevExit = randomDominoValue(difficulty);
        entryExpectedVal[0] = prevExit;
        entryText[0] = String.valueOf(prevExit);

        for (int i = 0; i < totalCards; i++) {
            if (i > 0) {
                entryExpectedVal[i] = exitNumberVal[i - 1];
                String[] expr = buildDominoExpression(entryExpectedVal[i], difficulty);
                entryText[i] = expr[0];
            }
            // Angka baru di sisi keluar kartu (tidak berhubungan dengan sisi masuk dalam 1 kartu)
            int nextNum = randomDominoValue(difficulty);
            while (nextNum == entryExpectedVal[i]) {
                nextNum = randomDominoValue(difficulty);
            }
            exitNumberVal[i] = nextNum;
            exitText[i] = String.valueOf(nextNum);
        }

        // Konfigurasi Geometri Jalur Huruf 'S' 15 Kartu Persegi Panjang 2:1 (0px Gap)
        // Satuan u = 64px -> Horizontal = 128x64, Vertikal Berdiri = 64x128
        final int u = 64;
        final int horizW = u * 2; // 128
        final int horizH = u;     // 64
        final int vertW = u;      // 64
        final int vertH = u * 2;  // 128

        // Orientasi & arah aliran tiap slot:
        // 0..3: Baris bawah (4 horizontal, kiri -> kanan)
        // 4..5: Belokan kanan (2 vertikal berdiri, bawah -> atas)
        // 6..8: Baris tengah (3 horizontal, kanan -> kiri)
        // 9..10: Belokan kiri (2 vertikal berdiri, bawah -> atas)
        // 11..14: Baris atas (4 horizontal, kiri -> kanan)
        final boolean[] isVertical = {
            false, false, false, false,
            true,  true,
            false, false, false,
            true,  true,
            false, false, false, false
        };
        final boolean[] isReverse = {
            false, false, false, false,
            true,  true,
            true,  true,  true,
            true,  true,
            false, false, false, false
        };

        // Koordinat presisi 0px gap mengikuti jalur huruf S (start di bawah, end di atas)
        final int[] cardX = {
            0,       2 * u,   4 * u,   6 * u,   // 0..3 (Baris Bawah)
            8 * u,   8 * u,                     // 4..5 (Belokan Kanan Vertikal)
            6 * u,   4 * u,   2 * u,            // 6..8 (Baris Tengah)
            1 * u,   1 * u,                     // 9..10 (Belokan Kiri Vertikal)
            2 * u,   4 * u,   6 * u,   8 * u    // 11..14 (Baris Atas)
        };
        final int[] cardY = {
            6 * u,   6 * u,   6 * u,   6 * u,   // 0..3 (y = 384)
            5 * u,   3 * u,                     // 4 (y = 320..448), 5 (y = 192..320)
            3 * u,   3 * u,   3 * u,            // 6..8 (y = 192..256)
            2 * u,   0,                         // 9 (y = 128..256), 10 (y = 0..128)
            0,       0,       0,       0        // 11..14 (y = 0..64)
        };

        // Kumpulkan 10 kartu yang harus diinput pemain & acak urutannya
        final int[] handCardIds = new int[missingCards];
        int hIdx = 0;
        for (int i = 0; i < totalCards; i++) {
            if (!isFixedSlot[i]) {
                handCardIds[hIdx++] = i;
            }
        }
        for (int i = missingCards - 1; i > 0; i--) {
            int j = randomNumber(0, i);
            int tmp = handCardIds[i];
            handCardIds[i] = handCardIds[j];
            handCardIds[j] = tmp;
        }

        // State permainan (Tanpa Hint, hanya 3 Lives)
        final int[] lives = {3};
        final int[] placedCount = {0};
        final int[] selectedHandIdx = {-1};
        final boolean[] handUsed = new boolean[missingCards];
        final boolean[] isCrossing = {false};
        final int[] slotCardId = new int[totalCards];
        java.util.Arrays.fill(slotCardId, -1);
        for (int idx : fixedPositions) {
            slotCardId[idx] = idx;
        }

        // Palet warna tema Dungeon (Batu Kuno, Emas & Kristal Mistis)
        final Color dungeonBgOuter = new Color(13, 10, 28);
        final Color dungeonPanelBg = new Color(24, 18, 48);
        final Color dungeonBoardBg = new Color(18, 14, 38);
        final Color dungeonGoldBorder = new Color(212, 168, 83);
        final Color dungeonGoldText = new Color(255, 224, 140);
        final Color tileFixedBg = new Color(56, 48, 86);
        final Color tileFixedExitBg = new Color(70, 60, 104);
        final Color tileEmptyBg = new Color(33, 27, 62);
        final Color tilePlacedBg = new Color(30, 88, 72);
        final Color tilePlacedExitBg = new Color(38, 110, 88);
        final Color tileDeckBg = new Color(238, 229, 208);
        final Color tileDeckExitBg = new Color(224, 211, 182);
        final Color tileDividerColor = new Color(15, 12, 28);

        panel.setBackground(dungeonBgOuter);

        // HEADER ATAS (Judul, Level, Nyawa)
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(dungeonPanelBg);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(dungeonGoldBorder, 2),
            BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));

        JLabel titleLbl = new JLabel("⚔ DOMINO BRIDGE — TINGKAT " + difficulty + " ⚔");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 18));
        titleLbl.setForeground(dungeonGoldText);

        JLabel livesLbl = new JLabel("LIVES: ♥ ♥ ♥ (3/3)   |   TERPASANG: 0/10");
        livesLbl.setFont(new Font("Arial", Font.BOLD, 16));
        livesLbl.setForeground(new Color(255, 110, 110));

        topBar.add(titleLbl, BorderLayout.WEST);
        topBar.add(livesLbl, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // PAPAN TENGAH JALUR S (DENGAN LATAR BATU DUNGEON & OBOR)
        JPanel boardWrapper = new JPanel(new GridBagLayout()) {
            BufferedImage dungeonBgImg;

            {
                try {
                    dungeonBgImg = ImageIO.read(new File("src/element/background2.jpeg"));
                } catch (Exception ignored) {
                    dungeonBgImg = null;
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                if (dungeonBgImg != null) {
                    g2.drawImage(dungeonBgImg, 0, 0, getWidth(), getHeight(), this);
                    // Lapisan gelap transparan agar kartu domino tetap kontras dan jelas terbaca
                    g2.setColor(new Color(14, 10, 30, 185));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                } else {
                    GradientPaint gp = new GradientPaint(
                        0, 0, new Color(28, 20, 56),
                        0, getHeight(), new Color(12, 9, 26)
                    );
                    g2.setPaint(gp);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
                // Pola grid batu lantai dungeon halus
                g2.setColor(new Color(255, 255, 255, 12));
                for (int gx = 0; gx < getWidth(); gx += 48) {
                    g2.drawLine(gx, 0, gx, getHeight());
                }
                for (int gy = 0; gy < getHeight(); gy += 48) {
                    g2.drawLine(0, gy, getWidth(), gy);
                }
                g2.dispose();
            }
        };
        boardWrapper.setBorder(BorderFactory.createLineBorder(dungeonGoldBorder, 2));

        final int boardW = 10 * u; // 640
        final int boardH = 7 * u;  // 448
        JPanel boardCanvas = new JPanel(null);
        boardCanvas.setPreferredSize(new Dimension(boardW + 40, boardH + 56));
        boardCanvas.setOpaque(false);

        final int offsetX = 20;
        final int offsetY = 28;

        JLabel startTag = new JLabel("▶ START", SwingConstants.CENTER);
        startTag.setFont(new Font("Arial", Font.BOLD, 12));
        startTag.setOpaque(true);
        startTag.setBackground(new Color(22, 101, 52));
        startTag.setForeground(new Color(187, 247, 208));
        startTag.setBorder(BorderFactory.createLineBorder(dungeonGoldBorder, 1));
        startTag.setBounds(offsetX, offsetY + 7 * u + 3, 84, 21);
        boardCanvas.add(startTag);

        JLabel endTag = new JLabel("★ END", SwingConstants.CENTER);
        endTag.setFont(new Font("Arial", Font.BOLD, 12));
        endTag.setOpaque(true);
        endTag.setBackground(new Color(146, 64, 14));
        endTag.setForeground(new Color(254, 240, 138));
        endTag.setBorder(BorderFactory.createLineBorder(dungeonGoldBorder, 1));
        endTag.setBounds(offsetX + 10 * u - 84, offsetY - 24, 84, 21);
        boardCanvas.add(endTag);

        // Sprite karakter pemain yang bersiap di START dan berjalan ke END setelah jembatan selesai
        final BufferedImage[][] bridgeWalkSprites = new BufferedImage[4][3];
        boolean hasBridgeSprite = false;
        try {
            BufferedImage sheet = ImageIO.read(new File("src/element/Character_TileSet.png"));
            if (sheet != null) {
                for (int f = 0; f < 3; f++) {
                    int col = 9 + f;
                    bridgeWalkSprites[0][f] = extractCharacterFrame(sheet, col, 4); // Bawah
                    bridgeWalkSprites[2][f] = extractCharacterFrame(sheet, col, 5); // Kiri
                    bridgeWalkSprites[3][f] = extractCharacterFrame(sheet, col, 6); // Kanan
                    bridgeWalkSprites[1][f] = extractCharacterFrame(sheet, col, 7); // Atas
                }
                hasBridgeSprite = true;
            }
        } catch (Exception ignored) {
            hasBridgeSprite = false;
        }
        final boolean useSpriteImg = hasBridgeSprite;

        final JLabel walkerLabel = new JLabel("🧙", SwingConstants.CENTER);
        walkerLabel.setFont(new Font("Arial", Font.BOLD, 28));
        walkerLabel.setForeground(new Color(125, 211, 252));
        final int spriteBoxSize = 44;
        if (useSpriteImg) {
            walkerLabel.setText("");
            walkerLabel.setIcon(new ImageIcon(scaleImage(bridgeWalkSprites[3][0], spriteBoxSize, spriteBoxSize)));
        }
        // Posisi awal karakter tepat di kotak START (bawah kartu pertama)
        final int startBoxCenterX = offsetX + 42 - spriteBoxSize / 2;
        final int startBoxCenterY = offsetY + 7 * u + 3 + 10 - spriteBoxSize / 2;
        walkerLabel.setBounds(
            startBoxCenterX,
            startBoxCenterY,
            spriteBoxSize,
            spriteBoxSize
        );
        boardCanvas.add(walkerLabel);

        // Animasi prosedural karakter menyeberangi jembatan dari kotak START ke END
        final Runnable startBridgeWalk = () -> {
            isCrossing[0] = true;
            livesLbl.setText("JEMBATAN SELESAI! Karakter berjalan dari START ke END...");

            // Titik awal kotak START + titik tengah tiap kartu (0..14) + titik akhir END
            final int totalWaypoints = totalCards + 2;
            final int[] wpX = new int[totalWaypoints];
            final int[] wpY = new int[totalWaypoints];
            wpX[0] = startBoxCenterX;
            wpY[0] = startBoxCenterY;
            for (int i = 0; i < totalCards; i++) {
                int cw = isVertical[i] ? vertW : horizW;
                int ch = isVertical[i] ? vertH : horizH;
                wpX[i + 1] = offsetX + cardX[i] + (cw - spriteBoxSize) / 2;
                wpY[i + 1] = offsetY + cardY[i] + (ch - spriteBoxSize) / 2;
            }
            wpX[totalCards + 1] = offsetX + cardX[totalCards - 1] + horizW - spriteBoxSize / 2;
            wpY[totalCards + 1] = offsetY + cardY[totalCards - 1] + (horizH - spriteBoxSize) / 2;

            final int[] segIdx = {0};
            final int[] stepInSeg = {0};
            final int stepsPerSeg = 8;
            final int[] animTick = {0};

            Timer walkTimer = new Timer(35, null);
            walkTimer.addActionListener(ev -> {
                if (segIdx[0] >= totalWaypoints - 1) {
                    walkTimer.stop();
                    JOptionPane.showMessageDialog(panel, "Selamat! Karakter berhasil menyeberangi jembatan dari START ke END!");
                    finishMinigame(true, "Domino Bridge berhasil diselesaikan!");
                    return;
                }

                int x1 = wpX[segIdx[0]];
                int y1 = wpY[segIdx[0]];
                int x2 = wpX[segIdx[0] + 1];
                int y2 = wpY[segIdx[0] + 1];

                // Tentukan arah hadap sprite (0=bawah, 1=atas, 2=kiri, 3=kanan)
                int dir = 3;
                int dx = x2 - x1;
                int dy = y2 - y1;
                if (Math.abs(dx) >= Math.abs(dy)) {
                    dir = (dx >= 0) ? 3 : 2;
                } else {
                    dir = (dy < 0) ? 1 : 0;
                }

                stepInSeg[0]++;
                animTick[0]++;
                double t = (double) stepInSeg[0] / stepsPerSeg;
                int curX = (int) Math.round(x1 + (x2 - x1) * t);
                int curY = (int) Math.round(y1 + (y2 - y1) * t);

                if (useSpriteImg) {
                    int frame = (animTick[0] / 2) % 3;
                    walkerLabel.setIcon(new ImageIcon(scaleImage(bridgeWalkSprites[dir][frame], spriteBoxSize, spriteBoxSize)));
                }
                walkerLabel.setLocation(curX, curY);
                boardCanvas.repaint();

                if (stepInSeg[0] >= stepsPerSeg) {
                    segIdx[0]++;
                    stepInSeg[0] = 0;
                }
            });
            walkTimer.start();
        };

        final JButton[] handButtons = new JButton[missingCards];
        final JLabel[][] slotLabels = new JLabel[totalCards][2];
        final JPanel[] slotPanels = new JPanel[totalCards];

        // Render 15 slot di papan jalur S
        for (int pos = 0; pos < totalCards; pos++) {
            final int slotPos = pos;
            final boolean vert = isVertical[pos];
            final boolean rev = isReverse[pos];
            int w = vert ? vertW : horizW;
            int h = vert ? vertH : horizH;

            JPanel tilePanel = new JPanel(new GridLayout(vert ? 2 : 1, vert ? 1 : 2, 0, 0));
            tilePanel.setBounds(offsetX + cardX[pos], offsetY + cardY[pos], w, h);
            tilePanel.setBorder(BorderFactory.createLineBorder(
                isFixedSlot[pos] ? dungeonGoldBorder : new Color(124, 106, 175), 2
            ));
            tilePanel.setBackground(isFixedSlot[pos] ? tileFixedBg : tileEmptyBg);
            slotPanels[pos] = tilePanel;

            String textA;
            String textB;
            if (isFixedSlot[pos]) {
                textA = rev ? exitText[pos] : entryText[pos];
                textB = rev ? entryText[pos] : exitText[pos];
            } else {
                textA = "?";
                textB = "?";
            }

            JLabel sideA = new JLabel("<html><div style='text-align:center;'>" + textA + "</div></html>", SwingConstants.CENTER);
            JLabel sideB = new JLabel("<html><div style='text-align:center;'>" + textB + "</div></html>", SwingConstants.CENTER);
            sideA.setFont(new Font("Arial", Font.BOLD, vert ? 11 : 12));
            sideB.setFont(new Font("Arial", Font.BOLD, vert ? 11 : 12));
            sideA.setForeground(isFixedSlot[pos] ? Color.WHITE : new Color(180, 170, 215));
            sideB.setForeground(isFixedSlot[pos] ? dungeonGoldText : new Color(180, 170, 215));
            sideA.setOpaque(true);
            sideB.setOpaque(true);

            if (isFixedSlot[pos]) {
                sideA.setBackground(rev ? tileFixedExitBg : tileFixedBg);
                sideB.setBackground(rev ? tileFixedBg : tileFixedExitBg);
            } else {
                sideA.setBackground(tileEmptyBg);
                sideB.setBackground(tileEmptyBg);
            }
            // Kartu di jembatan tidak diberi garis pembatas di tengah agar lebih estetik
            sideA.setBorder(null);

            slotLabels[pos][0] = sideA;
            slotLabels[pos][1] = sideB;
            tilePanel.add(sideA);
            tilePanel.add(sideB);

            if (!isFixedSlot[pos]) {
                tilePanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                tilePanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (isCrossing[0]) return;
                        if (slotCardId[slotPos] != -1) return;
                        if (selectedHandIdx[0] < 0) {
                            JOptionPane.showMessageDialog(panel, "Pilih salah satu kartu dari kotak dek di bawah terlebih dahulu!");
                            return;
                        }

                        int hIndex = selectedHandIdx[0];
                        int chosenCardId = handCardIds[hIndex];

                        // Cek kesesuaian orientasi (Horizontal vs Vertikal Berdiri)
                        if (isVertical[chosenCardId] != isVertical[slotPos]) {
                            JOptionPane.showMessageDialog(
                                panel,
                                isVertical[slotPos]
                                    ? "Slot ini berbentuk VERTIKAL BERDIRI! Pilih kartu dari kotak vertikal."
                                    : "Slot ini berbentuk HORIZONTAL! Pilih kartu dari kotak horizontal."
                            );
                            return;
                        }

                        // Cek sambungan nilai matematika antar-kartu:
                        // Nilai operasi masuk kartu ini harus sama dengan angka keluar slot sebelumnya,
                        // dan angka keluar kartu ini harus sama dengan nilai operasi masuk slot sesudahnya.
                        int prevExitRequired = (slotPos == 0)
                            ? entryExpectedVal[0]
                            : (slotCardId[slotPos - 1] != -1 ? exitNumberVal[slotCardId[slotPos - 1]] : exitNumberVal[slotPos - 1]);

                        int nextEntryRequired = (slotPos == totalCards - 1)
                            ? exitNumberVal[chosenCardId]
                            : (slotCardId[slotPos + 1] != -1 ? entryExpectedVal[slotCardId[slotPos + 1]] : entryExpectedVal[slotPos + 1]);

                        boolean matchPrev = (entryExpectedVal[chosenCardId] == prevExitRequired);
                        boolean matchNext = (exitNumberVal[chosenCardId] == nextEntryRequired);

                        if (matchPrev && matchNext) {
                            slotCardId[slotPos] = chosenCardId;
                            handUsed[hIndex] = true;
                            placedCount[0]++;

                            String placedA = rev ? exitText[chosenCardId] : entryText[chosenCardId];
                            String placedB = rev ? entryText[chosenCardId] : exitText[chosenCardId];

                            slotPanels[slotPos].setBorder(BorderFactory.createLineBorder(new Color(110, 231, 183), 2));
                            slotLabels[slotPos][0].setText("<html><div style='text-align:center;'>" + placedA + "</div></html>");
                            slotLabels[slotPos][1].setText("<html><div style='text-align:center;'>" + placedB + "</div></html>");
                            slotLabels[slotPos][0].setForeground(Color.WHITE);
                            slotLabels[slotPos][1].setForeground(new Color(254, 240, 138));
                            slotLabels[slotPos][0].setBackground(rev ? tilePlacedExitBg : tilePlacedBg);
                            slotLabels[slotPos][1].setBackground(rev ? tilePlacedBg : tilePlacedExitBg);
                            // Tanpa garis pembatas di tengah setelah terpasang di jembatan
                            slotLabels[slotPos][0].setBorder(null);

                            handButtons[hIndex].setEnabled(false);
                            handButtons[hIndex].setVisible(false);
                            selectedHandIdx[0] = -1;

                            String hearts = "";
                            for (int l = 0; l < lives[0]; l++) hearts += "♥ ";
                            livesLbl.setText("LIVES: " + hearts.trim() + " (" + lives[0] + "/3)   |   TERPASANG: " + placedCount[0] + "/10");

                            if (placedCount[0] == missingCards) {
                                startBridgeWalk.run();
                            }
                        } else {
                            // Salah -> -1 live
                            lives[0]--;
                            String hearts = "";
                            for (int l = 0; l < lives[0]; l++) hearts += "♥ ";
                            if (lives[0] <= 0) {
                                livesLbl.setText("LIVES: HABIS (0/3)");
                                handleChallengeFailure(panel, 0, "Sambungan salah! Nyawa habis (0/3) pada Domino Bridge.");
                            } else {
                                livesLbl.setText("LIVES: " + hearts.trim() + " (" + lives[0] + "/3)   |   TERPASANG: " + placedCount[0] + "/10");
                                JOptionPane.showMessageDialog(panel, "Sambungan tidak cocok! Nyawa berkurang 1 (Sisa nyawa: " + lives[0] + ").");
                            }
                        }
                    }
                });
            }

            boardCanvas.add(tilePanel);
        }
        boardCanvas.setComponentZOrder(walkerLabel, 0);

        boardWrapper.add(boardCanvas);
        panel.add(boardWrapper, BorderLayout.CENTER);

        // BAGIAN BAWAH: 2 KOTAK DEK KARTU TERPISAH (HORIZONTAL & VERTIKAL BERDIRI)
        JPanel bottomDeckContainer = new JPanel(new GridLayout(1, 2, 12, 0));
        bottomDeckContainer.setBackground(dungeonBgOuter);

        JPanel horizDeckBox = new JPanel(new BorderLayout(4, 4));
        horizDeckBox.setBackground(dungeonPanelBg);
        horizDeckBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(dungeonGoldBorder, 2),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        JLabel horizDeckTitle = new JLabel("KOTAK KARTU HORIZONTAL (Klik untuk memilih)");
        horizDeckTitle.setFont(new Font("Arial", Font.BOLD, 12));
        horizDeckTitle.setForeground(dungeonGoldText);
        horizDeckBox.add(horizDeckTitle, BorderLayout.NORTH);

        JPanel horizCardsGrid = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        horizCardsGrid.setBackground(dungeonBoardBg);
        horizDeckBox.add(horizCardsGrid, BorderLayout.CENTER);

        JPanel vertDeckBox = new JPanel(new BorderLayout(4, 4));
        vertDeckBox.setBackground(dungeonPanelBg);
        vertDeckBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(dungeonGoldBorder, 2),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        JLabel vertDeckTitle = new JLabel("KOTAK KARTU BERDIRI / BELOKAN (Klik untuk memilih)");
        vertDeckTitle.setFont(new Font("Arial", Font.BOLD, 12));
        vertDeckTitle.setForeground(dungeonGoldText);
        vertDeckBox.add(vertDeckTitle, BorderLayout.NORTH);

        JPanel vertCardsGrid = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        vertCardsGrid.setBackground(dungeonBoardBg);
        vertDeckBox.add(vertCardsGrid, BorderLayout.CENTER);

        for (int i = 0; i < missingCards; i++) {
            final int hIndex = i;
            int cId = handCardIds[i];
            boolean vert = isVertical[cId];

            JButton cardBtn = new JButton();
            cardBtn.setLayout(new GridLayout(vert ? 2 : 1, vert ? 1 : 2, 0, 0));
            cardBtn.setPreferredSize(vert ? new Dimension(66, 118) : new Dimension(136, 56));
            cardBtn.setBackground(tileDeckBg);
            cardBtn.setOpaque(true);
            cardBtn.setContentAreaFilled(false);
            cardBtn.setFocusPainted(false);
            cardBtn.setBorder(BorderFactory.createLineBorder(dungeonGoldBorder, 2));
            cardBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            boolean rev = isReverse[cId];

            String topOrLeft = rev ? exitText[cId] : entryText[cId];
            String bottomOrRight = rev ? entryText[cId] : exitText[cId];

            JLabel lbl1 = new JLabel("<html><div style='text-align:center;'>" + topOrLeft + "</div></html>", SwingConstants.CENTER);
            JLabel lbl2 = new JLabel("<html><div style='text-align:center;'>" + bottomOrRight + "</div></html>", SwingConstants.CENTER);
            lbl1.setFont(new Font("Arial", Font.BOLD, 11));
            lbl2.setFont(new Font("Arial", Font.BOLD, 11));
            lbl1.setForeground(tileDividerColor);
            lbl2.setForeground(tileDividerColor);
            lbl1.setOpaque(true);
            lbl2.setOpaque(true);
            lbl1.setBackground(rev ? tileDeckExitBg : tileDeckBg);
            lbl2.setBackground(rev ? tileDeckBg : tileDeckExitBg);
            lbl1.setBorder(BorderFactory.createMatteBorder(0, 0, vert ? 2 : 0, vert ? 0 : 2, tileDividerColor));

            cardBtn.add(lbl1);
            cardBtn.add(lbl2);

            cardBtn.addActionListener(e -> {
                if (handUsed[hIndex] || isCrossing[0]) return;
                selectedHandIdx[0] = hIndex;
                for (int k = 0; k < missingCards; k++) {
                    if (!handUsed[k] && handButtons[k] != null) {
                        handButtons[k].setBorder(BorderFactory.createLineBorder(
                            k == hIndex ? new Color(56, 189, 248) : dungeonGoldBorder,
                            k == hIndex ? 3 : 2
                        ));
                    }
                }
            });

            handButtons[i] = cardBtn;
            if (vert) {
                vertCardsGrid.add(cardBtn);
            } else {
                horizCardsGrid.add(cardBtn);
            }
        }

        bottomDeckContainer.add(horizDeckBox);
        bottomDeckContainer.add(vertDeckBox);
        panel.add(bottomDeckContainer, BorderLayout.SOUTH);

        panel.revalidate();
        panel.repaint();
    }

    // ==========================================
    // PLAY FUNCTIONS
    // ==========================================

    static void playNumberHunt(JPanel panel) {
        lastMinigameSuccess = false;
        panel.removeAll();
        panel.setBackground(new Color(25, 25, 35));

        String diff = currentDifficulty[0];
        int maxNum;
        int maxTries;
        if (diff.equals("SD")) { maxNum = 50; maxTries = 7; }
        else if (diff.equals("SMP")) { maxNum = 100; maxTries = 7; }
        else { maxNum = 500; maxTries = 9; }

        final int target = randomNumber(1, maxNum);
        final int finalMaxTries = maxTries;
        final int[] attempts = {0};

        panel.add(createGameTitle("Number Hunt"), BorderLayout.NORTH);

        JPanel center = createCenterContent();

        center.add(createWhiteLabel("Tebak angka antara 1 dan " + maxNum + ".", 20));
        center.add(Box.createVerticalStrut(10));
        final JLabel hint = createWhiteLabel("Sisa percobaan: " + maxTries, 16);
        hint.setForeground(Color.YELLOW);
        center.add(hint);
        center.add(Box.createVerticalStrut(20));

        final JTextField input = new JTextField();
        input.setMaximumSize(new Dimension(300, 40));
        input.setFont(new Font("Arial", Font.PLAIN, 18));
        input.setHorizontalAlignment(JTextField.CENTER);
        center.add(input);
        center.add(Box.createVerticalStrut(15));

        JButton submit = new JButton("Tebak");
        submit.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(submit);

        panel.add(center, BorderLayout.CENTER);

        Runnable doGuess = () -> {
            try {
                int guess = Integer.parseInt(input.getText().trim());
                attempts[0]++;
                int remaining = finalMaxTries - attempts[0];

                if (guess == target) {
                    finishMinigame(true, null);
                    return;
                }
                if (attempts[0] >= finalMaxTries) {
                    finishMinigame(false, "Angkanya adalah " + target);
                    return;
                }
                if (guess < target) {
                    hint.setText("Lebih besar! Sisa percobaan: " + remaining);
                } else {
                    hint.setText("Lebih kecil! Sisa percobaan: " + remaining);
                }
                input.setText("");
            } catch (NumberFormatException ex) {
                hint.setText("Masukkan angka yang valid! Sisa: " + (finalMaxTries - attempts[0]));
            }
        };

        submit.addActionListener(e -> doGuess.run());
        input.addActionListener(e -> doGuess.run());

        panel.revalidate();
        panel.repaint();
    }

    static void playSignManipulation(JPanel panel) {
        lastMinigameSuccess = false;
        panel.removeAll();
        panel.setBackground(new Color(25, 25, 35));

        String diff = currentDifficulty[0];
        int numCount;
        if (diff.equals("SD")) numCount = 2;
        else if (diff.equals("SMP")) numCount = 3;
        else numCount = 5;

        int numOps = numCount - 1;

        int[] values = new int[numCount];
        String[] displays = new String[numCount];
        for (int i = 0; i < numCount; i++) {
            values[i] = randomNumber(2, 9);
            displays[i] = String.valueOf(values[i]);
        }

        if (diff.equals("SMP")) {
            int idx = randomNumber(1, numCount - 1);
            int base = randomNumber(2, 5);
            int exp = randomNumber(2, 3);
            values[idx] = (int)Math.pow(base, exp);
            displays[idx] = base + "^" + exp;
        }

        String[] ops = {"+", "-", "x", "/"};
        String[] answer = new String[numOps];

        int result = values[0];

        for (int i = 0; i < numOps; i++) {
            String op;

            do {
                op = ops[randomNumber(0, 3)];
            } while (op.equals("/") &&
                    (values[i+1] == 0 || result % values[i+1] != 0));

            answer[i] = op;

            if (op.equals("+")) {
                result += values[i+1];
            } else if (op.equals("-")) {
                result -= values[i+1];
            } else if (op.equals("x")) {
                result *= values[i+1];
            } else if (op.equals("/")) {
                result /= values[i+1];
            }
        }

        panel.add(createGameTitle("Sign Manipulation"), BorderLayout.NORTH);

        JPanel center = createCenterContent();

        if (numOps > 1) {
            center.add(createWhiteLabel("Hitung dari kiri ke kanan.", 14));
            center.add(Box.createVerticalStrut(15));
        }

        JPanel eqPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        eqPanel.setBackground(new Color(25, 25, 35));

        java.util.ArrayList<JComboBox<String>> combos = new java.util.ArrayList<>();
        for (int i = 0; i < numCount; i++) {
            JLabel numLabel = new JLabel(displays[i]);
            numLabel.setForeground(Color.WHITE);
            numLabel.setFont(new Font("Arial", Font.BOLD, 22));
            eqPanel.add(numLabel);

            if (i < numOps) {
                JComboBox<String> combo = new JComboBox<>(new String[]{"?", "+", "-", "x", "/"});
                combo.setFont(new Font("Arial", Font.PLAIN, 18));
                combos.add(combo);
                eqPanel.add(combo);
            }
        }
        JLabel eqLabel = new JLabel("= " + result);
        eqLabel.setForeground(Color.WHITE);
        eqLabel.setFont(new Font("Arial", Font.BOLD, 22));
        eqPanel.add(eqLabel);

        center.add(eqPanel);
        center.add(Box.createVerticalStrut(25));

        JButton submit = new JButton("Jawab");
        submit.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(submit);

        panel.add(center, BorderLayout.CENTER);

        final int finalNumOps = numOps;
        final int finalResult = result;

        submit.addActionListener(e -> {
            double calc = values[0];
            boolean invalid = false;
            for (int i = 0; i < finalNumOps; i++) {
                String op = (String) combos.get(i).getSelectedItem();
                if (op.equals("?")) { invalid = true; break; }
                if (op.equals("+")) calc += values[i+1];
                else if (op.equals("-")) calc -= values[i+1];
                else if (op.equals("x")) calc *= values[i+1];
                else if (op.equals("/")) {
                    if (values[i+1] == 0) { invalid = true; break; }
                    calc /= values[i+1];
                }
            }
            boolean correct = !invalid && Math.abs(calc - finalResult) < 0.0001;
            if (correct) finishMinigame(true, null);
            else finishMinigame(false, "Jawaban benar: " + String.join(" ", answer));
        });

        panel.revalidate();
        panel.repaint();
    }

    static String[] generateTruthGateStatement(String difficulty) {
        boolean makeTrue = randomNumber(0, 1) == 1;

        if (difficulty.equals("SD")) {
            if (randomNumber(1, 2) == 1) {
                int a = randomNumber(1, 20);
                int b = randomNumber(1, 20);
                int correct = a + b;
                int shown = makeTrue ? correct : correct + randomNumber(1, 5);
                return new String[]{a + " + " + b + " = " + shown, String.valueOf(shown == correct)};
            } else {
                int a = randomNumber(2, 10);
                int b = randomNumber(2, 10);
                int correct = a * b;
                int shown = makeTrue ? correct : correct + randomNumber(1, 10);
                return new String[]{a + " x " + b + " = " + shown, String.valueOf(shown == correct)};
            }
        } else if (difficulty.equals("SMP")) {
            int a = randomNumber(2, 10);
            int b = randomNumber(2, 3);
            int correct = (int)Math.pow(a, b);
            int shown = makeTrue ? correct : correct + randomNumber(1, 10);
            return new String[]{a + "^" + b + " = " + shown, String.valueOf(shown == correct)};
        } else {
            if (randomNumber(1, 2) == 1) {
                String[] angles = {"sin 0", "sin 30", "sin 90", "cos 0", "cos 60", "cos 90", "tan 0", "tan 45", "2/3", "1/3", "3/4", "1/4", "1/3", "sin 180", "sin 270", "sin 360", "cos 180", "cos 270", "cos 360", "tan 180", "tan 360"};
                double[] vals = {
                    0.0, 0.5, 1.0,
                    1.0, 0.5, 0.0,
                    0.0, 1.0,
                    0.6667, 0.3333, 0.75, 0.25, 0.3333,
                    0.0, -1.0, 0.0,
                    -1.0, 0.0, 1.0,
                    0.0, 0.0
                };
                int idx = randomNumber(0, angles.length - 1);
                double correct = vals[idx];
                double shown = makeTrue ? correct : correct + 0.1;
                return new String[]{angles[idx] + " = " + String.format("%.1f", shown),
                                    String.valueOf(Math.abs(shown - correct) < 0.001)};
            } else {
                int base = randomNumber(2, 5);
                int power = randomNumber(1, 4);
                int arg = (int)Math.pow(base, power);
                int shown = makeTrue ? power : power + 1;
                return new String[]{"log_" + base + "(" + arg + ") = " + shown,
                                    String.valueOf(shown == power)};
            }
        }
    }

    static void playTruthGate(JPanel panel) {
        lastMinigameSuccess = false;
        panel.removeAll();
        panel.setBackground(new Color(25, 25, 35));

        String[] q = generateTruthGateStatement(currentDifficulty[0]);
        final boolean correctAnswer = q[1].equals("true");

        panel.add(createGameTitle("Truth Gate"), BorderLayout.NORTH);

        JPanel center = createCenterContent();

        JLabel questionLabel = new JLabel(
            "<html><div style='text-align:center;width:600px;font-size:22px;'>"
            + q[0] + "</div></html>"
        );
        questionLabel.setForeground(Color.WHITE);
        questionLabel.setFont(new Font("Arial", Font.BOLD, 22));
        questionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(questionLabel);
        center.add(Box.createVerticalStrut(40));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 10));
        buttons.setBackground(new Color(25, 25, 35));
        buttons.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton trueBtn = new JButton("TRUE");
        trueBtn.setFont(new Font("Arial", Font.BOLD, 18));
        trueBtn.setPreferredSize(new Dimension(150, 50));

        JButton falseBtn = new JButton("FALSE");
        falseBtn.setFont(new Font("Arial", Font.BOLD, 18));
        falseBtn.setPreferredSize(new Dimension(150, 50));

        buttons.add(trueBtn);
        buttons.add(falseBtn);
        center.add(buttons);

        panel.add(center, BorderLayout.CENTER);

        trueBtn.addActionListener(e -> finishMinigame(correctAnswer, null));
        falseBtn.addActionListener(e -> finishMinigame(!correctAnswer, null));

        panel.revalidate();
        panel.repaint();
    }

    static void playOrderTrial(JPanel panel) {
        lastMinigameSuccess = false;
        panel.removeAll();
        panel.setBackground(new Color(25, 25, 35));

        String diff = currentDifficulty[0];
        int count = 5;

        double[] values = new double[count];
        String[] displays = new String[count];

        for (int i = 0; i < count; i++) {
            if (diff.equals("SD")) {
                if (randomNumber(1, 4) == 1) {
                    double v = randomNumber(-100, 100) + randomNumber(1, 9) / 10.0;
                    values[i] = v;
                    displays[i] = String.format("%.1f", v);
                } else {
                    values[i] = randomNumber(-100, 100);
                    displays[i] = String.valueOf((int)values[i]);
                }
            } else if (diff.equals("SMP")) {
                if (randomNumber(1, 3) == 1) {
                    int base = randomNumber(2, 5);
                    int exp = randomNumber(2, 3);
                    values[i] = Math.pow(base, exp);
                    displays[i] = base + "^" + exp;
                } else {
                    values[i] = randomNumber(-20, 20);
                    displays[i] = String.valueOf((int)values[i]);
                }
            } else {
                String[] trigDisplays = {"sin 0", "sin 90", "sin 180", "cos 0", "cos 90",
                                         "cos 180", "tan 0", "tan 45", "2 sin 90", "3 cos 0",
                                         "-2 cos 0", "2 cos 90","1","2","3","0","-1","-2","-3"};
                double[] trigValues = {0, 1, 0, 1, 0, -1, 0, 1, 2, 3, -2, 0, 1, 2, 3, 0, -1, -2, -3};
                int idx = randomNumber(0, trigDisplays.length - 1);
                values[i] = trigValues[idx];
                displays[i] = trigDisplays[idx];
            }
        }

        Integer[] sortedIdx = new Integer[count];
        for (int i = 0; i < count; i++) sortedIdx[i] = i;
        final double[] finalValues = values;
        java.util.Arrays.sort(sortedIdx, (a, b) -> Double.compare(finalValues[b], finalValues[a]));

        panel.add(createGameTitle("Order Trial"), BorderLayout.NORTH);

        JPanel center = createCenterContent();

        center.add(createWhiteLabel("Urutkan dari BESAR ke KECIL (isi index-nya, pisahkan dengan koma).", 14));
        center.add(Box.createVerticalStrut(15));

        StringBuilder sb = new StringBuilder("<html><div style='text-align:left;font-size:16px;'>");
        for (int i = 0; i < count; i++) {
            sb.append((i+1)).append(". ").append(displays[i]).append("<br>");
        }
        sb.append("</div></html>");
        JLabel seqLabel = new JLabel(sb.toString());
        seqLabel.setForeground(Color.WHITE);
        seqLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(seqLabel);
        center.add(Box.createVerticalStrut(20));

        center.add(createWhiteLabel("Contoh format: 5,2,1,3,4", 12));
        center.add(Box.createVerticalStrut(10));

        final JTextField input = new JTextField();
        input.setMaximumSize(new Dimension(400, 40));
        input.setFont(new Font("Arial", Font.PLAIN, 16));
        input.setHorizontalAlignment(JTextField.CENTER);
        center.add(input);
        center.add(Box.createVerticalStrut(15));

        JButton submit = new JButton("Jawab");
        submit.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(submit);

        panel.add(center, BorderLayout.CENTER);

        final int finalCount = count;

        submit.addActionListener(e -> {
            String[] parts = input.getText().trim().split(",");
            if (parts.length != finalCount) {
                JOptionPane.showMessageDialog(panel,
                    "Isi " + finalCount + " index, dipisah koma.",
                    "Format Salah", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int[] order = new int[finalCount];
            boolean parseOk = true;
            try {
                for (int i = 0; i < finalCount; i++) {
                    order[i] = Integer.parseInt(parts[i].trim()) - 1;
                }
            } catch (NumberFormatException ex) {
                parseOk = false;
            }
            if (!parseOk) {
                JOptionPane.showMessageDialog(panel,
                    "Angka tidak valid.", "Format Salah", JOptionPane.WARNING_MESSAGE);
                return;
            }
            boolean[] used = new boolean[finalCount];
            boolean allUsed = true;
            for (int idx : order) {
                if (idx < 0 || idx >= finalCount || used[idx]) { allUsed = false; break; }
                used[idx] = true;
            }
            if (!allUsed) {
                JOptionPane.showMessageDialog(panel,
                    "Index tidak valid / dobel.", "Format Salah", JOptionPane.WARNING_MESSAGE);
                return;
            }
            boolean correct = true;
            for (int i = 1; i < finalCount; i++) {
                if (values[order[i-1]] < values[order[i]]) { correct = false; break; }
            }
            if (correct) finishMinigame(true, null);
            else {
                StringBuilder ans = new StringBuilder();
                for (int i = 0; i < finalCount; i++) {
                    if (i > 0) ans.append(",");
                    ans.append(sortedIdx[i] + 1);
                }
                finishMinigame(false, "Urutan benar: " + ans.toString());
            }
        });

        panel.revalidate();
        panel.repaint();
    }

    static void playMissingRune(JPanel panel) {
        lastMinigameSuccess = false;
        panel.removeAll();
        panel.setBackground(new Color(25, 25, 35));

        String diff = currentDifficulty[0];
        int length = randomNumber(5, 7);

        int[] seq = new int[length];

        if (diff.equals("SD")) {
            int start = randomNumber(1, 20);
            int step = randomNumber(2, 5);
            for (int i = 0; i < length; i++) seq[i] = start + i * step;
        } else if (diff.equals("SMP")) {
            if (randomNumber(1, 2) == 1) {
                int start = randomNumber(1, 20);
                int step = randomNumber(2, 8);
                for (int i = 0; i < length; i++) seq[i] = start + i * step;
            } else {
                int start = randomNumber(-5, 5);
                int ratio = randomNumber(2, 3);
                for (int i = 0; i < length; i++) seq[i] = start * (int)Math.pow(ratio, i);
            }
        } else {
            int type = randomNumber(1, 4);
            if (type == 1) {
                int start = randomNumber(1, 5);
                for (int i = 0; i < length; i++) seq[i] = (start + i) * (start + i);
            } else if (type == 2) {
                int start = randomNumber(1, 5);
                for (int i = 0; i < length; i++) {
                    int n = start + i;
                    seq[i] = n * (n + 1);
                }
            } else if (type == 3) {
                int start = randomNumber(1, 3);
                for (int i = 0; i < length; i++) seq[i] = (int)Math.pow(2, i) + start;
            } else {
                int a = randomNumber(1, 5);
                int b = randomNumber(1, 5);
                seq[0] = a;
                seq[1] = b;
                for (int i = 2; i < length; i++) seq[i] = seq[i-1] + seq[i-2];
            }
        }

        int missingIdx = randomNumber(1, length - 2);
        final int correctAnswer = seq[missingIdx];

        panel.add(createGameTitle("Missing Rune"), BorderLayout.NORTH);

        JPanel center = createCenterContent();

        StringBuilder sb = new StringBuilder("<html><div style='font-size:22px;'>");
        for (int i = 0; i < length; i++) {
            if (i == missingIdx) sb.append("_");
            else sb.append(formatNumber(seq[i]));
            if (i < length - 1) sb.append(", ");
        }
        sb.append("</div></html>");
        JLabel seqLabel = new JLabel(sb.toString());
        seqLabel.setForeground(Color.WHITE);
        seqLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(seqLabel);
        center.add(Box.createVerticalStrut(25));

        center.add(createWhiteLabel("Angka yang hilang adalah:", 16));
        center.add(Box.createVerticalStrut(15));

        final JTextField input = new JTextField();
        input.setMaximumSize(new Dimension(300, 40));
        input.setFont(new Font("Arial", Font.PLAIN, 18));
        input.setHorizontalAlignment(JTextField.CENTER);
        center.add(input);
        center.add(Box.createVerticalStrut(15));

        JButton submit = new JButton("Jawab");
        submit.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(submit);

        panel.add(center, BorderLayout.CENTER);

        Runnable doCheck = () -> {
            try {
                int ans = Integer.parseInt(input.getText().trim());
                if (ans == correctAnswer) finishMinigame(true, null);
                else finishMinigame(false, "Jawaban benar: " + correctAnswer);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel,
                    "Masukkan angka bulat.", "Format Salah", JOptionPane.WARNING_MESSAGE);
            }
        };

        submit.addActionListener(e -> doCheck.run());
        input.addActionListener(e -> doCheck.run());

        panel.revalidate();
        panel.repaint();
    }

    static void playBiggerStone(JPanel panel) {
        lastMinigameSuccess = false;
        panel.removeAll();
        panel.setBackground(new Color(25, 25, 35));

        String diff = currentDifficulty[0];
        String leftDisplay;
        String rightDisplay;
        double leftVal;
        double rightVal;

        if (diff.equals("SD")) {
            int a1 = randomNumber(1, 9), a2 = randomNumber(1, 9);
            int b1 = randomNumber(1, 9), b2 = randomNumber(1, 9);
            leftDisplay = a1 + "/" + a2;
            rightDisplay = b1 + "/" + b2;
            leftVal = (double)a1 / a2;
            rightVal = (double)b1 / b2;
        } else if (diff.equals("SMP")) {
            int a = randomNumber(2, 9), p = randomNumber(2, 3);
            int b = randomNumber(2, 9), q = randomNumber(2, 3);
            leftDisplay = a + "^" + p;
            rightDisplay = b + "^" + q;
            leftVal = Math.pow(a, p);
            rightVal = Math.pow(b, q);
        } else {
            String[] angles = {"sin 0", "sin 30", "sin 90", "cos 0", "cos 60", "cos 90", "tan 0", "tan 45"};
            double[] vals = {0, 0.5, 1, 1, 0.5, 0, 0, 1};
            int i1 = randomNumber(0, angles.length - 1);
            int i2 = randomNumber(0, angles.length - 1);
            leftDisplay = angles[i1];
            rightDisplay = angles[i2];
            leftVal = vals[i1];
            rightVal = vals[i2];
        }

        final boolean greater = leftVal > rightVal + 0.000001;
        final boolean less = leftVal < rightVal - 0.000001;

        panel.add(createGameTitle("Bigger Stone"), BorderLayout.NORTH);

        JPanel center = createCenterContent();

        JLabel questionLabel = new JLabel(leftDisplay + "   ?   " + rightDisplay);
        questionLabel.setForeground(Color.WHITE);
        questionLabel.setFont(new Font("Arial", Font.BOLD, 30));
        questionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(questionLabel);
        center.add(Box.createVerticalStrut(30));

        center.add(createWhiteLabel("Isi dengan > , < , atau =", 16));
        center.add(Box.createVerticalStrut(20));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnPanel.setBackground(new Color(25, 25, 35));
        btnPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton greaterBtn = new JButton(">");
        JButton lessBtn = new JButton("<");
        JButton equalBtn = new JButton("=");
        greaterBtn.setFont(new Font("Arial", Font.BOLD, 24));
        lessBtn.setFont(new Font("Arial", Font.BOLD, 24));
        equalBtn.setFont(new Font("Arial", Font.BOLD, 24));
        greaterBtn.setPreferredSize(new Dimension(80, 60));
        lessBtn.setPreferredSize(new Dimension(80, 60));
        equalBtn.setPreferredSize(new Dimension(80, 60));

        btnPanel.add(greaterBtn);
        btnPanel.add(lessBtn);
        btnPanel.add(equalBtn);
        center.add(btnPanel);

        panel.add(center, BorderLayout.CENTER);

        greaterBtn.addActionListener(e -> finishMinigame(greater, greater ? null : "Seharusnya bukan >"));
        lessBtn.addActionListener(e -> finishMinigame(less, less ? null : "Seharusnya bukan <"));
        equalBtn.addActionListener(e -> finishMinigame(!greater && !less, (!greater && !less) ? null : "Seharusnya bukan ="));

        panel.revalidate();
        panel.repaint();
    }

    static void playKnowledgeTrial(JPanel panel) {
        lastMinigameSuccess = false;
        panel.removeAll();
        panel.setBackground(new Color(25, 25, 35));

        String[] q = generateManaQuestion(currentDifficulty[0]);

        panel.add(createGameTitle("Knowledge Trial"), BorderLayout.NORTH);

        JPanel center = createCenterContent();

        JLabel questionLabel = new JLabel(
            "<html><div style='text-align:center;width:620px;font-size:18px;'>"
            + q[0] + "</div></html>"
        );
        questionLabel.setForeground(Color.WHITE);
        questionLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        questionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(questionLabel);
        center.add(Box.createVerticalStrut(30));

        final JTextField input = new JTextField();
        input.setMaximumSize(new Dimension(400, 40));
        input.setFont(new Font("Arial", Font.PLAIN, 18));
        input.setHorizontalAlignment(JTextField.CENTER);
        center.add(input);
        center.add(Box.createVerticalStrut(15));

        JButton submit = new JButton("Jawab");
        submit.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(submit);

        panel.add(center, BorderLayout.CENTER);

        final String correctAns = q[1];

        Runnable doCheck = () -> {
            String answer = input.getText().trim();
            try {
                double userAns;
                if (answer.contains("/")) {
                    String[] p = answer.split("/");
                    userAns = Double.parseDouble(p[0].trim()) / Double.parseDouble(p[1].trim());
                } else {
                    userAns = Double.parseDouble(answer.replace(',', '.'));
                }
                double correctVal;
                if (correctAns.contains("/")) {
                    String[] p = correctAns.split("/");
                    correctVal = Double.parseDouble(p[0].trim()) / Double.parseDouble(p[1].trim());
                } else {
                    correctVal = Double.parseDouble(correctAns);
                }
                if (Math.abs(userAns - correctVal) < 0.000001) finishMinigame(true, null);
                else finishMinigame(false, "Jawaban benar: " + correctAns);
            } catch (Exception ex) {
                finishMinigame(false, "Jawaban benar: " + correctAns);
            }
        };

        submit.addActionListener(e -> doCheck.run());
        input.addActionListener(e -> doCheck.run());

        panel.revalidate();
        panel.repaint();
    }

    static void playPatternRecognition(JPanel panel) {
        lastMinigameSuccess = false;
        panel.removeAll();
        panel.setBackground(new Color(25, 25, 35));

        String diff = currentDifficulty[0];
        int showCount = randomNumber(4, 6);
        int totalCount = showCount + 1;

        int[] seq = new int[totalCount];

        if (diff.equals("SD")) {
            int start = randomNumber(1, 20);
            int step = randomNumber(1, 5);
            for (int i = 0; i < totalCount; i++) seq[i] = start + i * step;
        } else if (diff.equals("SMP")) {
            if (randomNumber(1, 2) == 1) {
                int start = randomNumber(1, 20);
                int step = randomNumber(2, 8);
                for (int i = 0; i < totalCount; i++) seq[i] = start + i * step;
            } else {
                int start = randomNumber(1, 5);
                int ratio = randomNumber(2, 3);
                for (int i = 0; i < totalCount; i++) seq[i] = start * (int)Math.pow(ratio, i);
            }
        } else {
            int type = randomNumber(1, 4);
            if (type == 1) {
                int start = randomNumber(1, 5);
                for (int i = 0; i < totalCount; i++) seq[i] = (start + i) * (start + i);
            } else if (type == 2) {
                int start = randomNumber(1, 5);
                for (int i = 0; i < totalCount; i++) {
                    int n = start + i;
                    seq[i] = n * (n + 1);
                }
            } else if (type == 3) {
                int start = randomNumber(1, 3);
                for (int i = 0; i < totalCount; i++) seq[i] = (int)Math.pow(2, i) + start;
            } else {
                int a = randomNumber(1, 5);
                int b = randomNumber(1, 5);
                seq[0] = a;
                seq[1] = b;
                for (int i = 2; i < totalCount; i++) seq[i] = seq[i-1] + seq[i-2];
            }
        }

        final int correctAnswer = seq[totalCount - 1];

        panel.add(createGameTitle("Pattern Recognition"), BorderLayout.NORTH);

        JPanel center = createCenterContent();

        StringBuilder sb = new StringBuilder("<html><div style='font-size:22px;'>");
        for (int i = 0; i < showCount; i++) {
            sb.append(formatNumber(seq[i]));
            sb.append(", ");
        }
        sb.append("?");
        sb.append("</div></html>");
        JLabel seqLabel = new JLabel(sb.toString());
        seqLabel.setForeground(Color.WHITE);
        seqLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(seqLabel);
        center.add(Box.createVerticalStrut(25));

        center.add(createWhiteLabel("Angka berikutnya adalah:", 16));
        center.add(Box.createVerticalStrut(15));

        final JTextField input = new JTextField();
        input.setMaximumSize(new Dimension(300, 40));
        input.setFont(new Font("Arial", Font.PLAIN, 18));
        input.setHorizontalAlignment(JTextField.CENTER);
        center.add(input);
        center.add(Box.createVerticalStrut(15));

        JButton submit = new JButton("Jawab");
        submit.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(submit);

        panel.add(center, BorderLayout.CENTER);

        Runnable doCheck = () -> {
            try {
                int ans = Integer.parseInt(input.getText().trim());
                if (ans == correctAnswer) finishMinigame(true, null);
                else finishMinigame(false, "Jawaban benar: " + correctAnswer);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel,
                    "Masukkan angka bulat.", "Format Salah", JOptionPane.WARNING_MESSAGE);
            }
        };

        submit.addActionListener(e -> doCheck.run());
        input.addActionListener(e -> doCheck.run());

        panel.revalidate();
        panel.repaint();
    }

    // ==========================================
    // MINIGAME WRAPPERS (chest)
    // ==========================================

    static void minigame1() {
        playNumberHunt(miniGamePanels[0]);
        sceneAction.accept("MiniGame1");
    }
    static void minigame2() {
        playSignManipulation(miniGamePanels[1]);
        sceneAction.accept("MiniGame2");
    }
    static void minigame3() {
        playTruthGate(miniGamePanels[2]);
        sceneAction.accept("MiniGame3");
    }
    static void minigame4() {
        playOrderTrial(miniGamePanels[3]);
        sceneAction.accept("MiniGame4");
    }
    static void minigame5() {
        playMissingRune(miniGamePanels[4]);
        sceneAction.accept("MiniGame5");
    }
    static void minigame6() {
        playBiggerStone(miniGamePanels[5]);
        sceneAction.accept("MiniGame6");
    }
    static void minigame7() {
        playKnowledgeTrial(miniGamePanels[6]);
        sceneAction.accept("MiniGame7");
    }
    static void minigame8() {
        playPatternRecognition(miniGamePanels[7]);
        sceneAction.accept("MiniGame8");
    }

    // ==========================================
    // CHALLENGE WRAPPERS (crystal)
    // ==========================================

    static void challenge1() {
        activeChallengeNum = 0;
        if (frame != null) {
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
        playDominoBridge(challengePanels[0]);
        sceneAction.accept("Challenge1");
    }

    // ==========================================
    // CHALLENGE 2: CRATE QUEST (100% PROSEDURAL / NON-OOP)
    // ==========================================
    static void playCrateQuest(JPanel panel) {
        lastMinigameSuccess = false;
        panel.removeAll();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBackground(new Color(11, 8, 26));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        final String difficulty = currentDifficulty[0];
        final int totalCrates = 16;
        final int boxCount = 4;

        // Palet warna Dungeon Batu & Peti Kayu
        final Color dungeonBgOuter = new Color(11, 8, 26);
        final Color dungeonPanelBg = new Color(24, 18, 48);
        final Color dungeonGoldBorder = new Color(212, 168, 83);
        final Color dungeonGoldText = new Color(255, 224, 140);
        final Color woodBase = new Color(138, 84, 38);
        final Color woodLight = new Color(176, 114, 58);

        // 1. Pilih 4 angka jawaban unik untuk 4 kotak target di atas
        final int[] boxAnswers = new int[boxCount];
        int filledBoxes = 0;
        while (filledBoxes < boxCount) {
            int candidate;
            if (difficulty.equals("SD")) {
                candidate = randomNumber(2, 10);
            } else if (difficulty.equals("SMP")) {
                candidate = randomNumber(5, 18);
            } else {
                candidate = randomNumber(10, 25);
            }

            boolean duplicate = false;
            for (int k = 0; k < filledBoxes; k++) {
                if (boxAnswers[k] == candidate) {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate) {
                boxAnswers[filledBoxes++] = candidate;
            }
        }

        // 2. Pembagian jumlah crate ke 4 kotak secara acak (tidak harus 4-4-4-4, total = 16)
        int c1 = randomNumber(1, 13);
        int c2 = randomNumber(1, 14);
        int c3 = randomNumber(1, 15);
        while (c1 == c2 || c2 == c3 || c1 == c3) {
            c1 = randomNumber(1, 13);
            c2 = randomNumber(1, 14);
            c3 = randomNumber(1, 15);
        }
        int[] cuts = {c1, c2, c3};
        java.util.Arrays.sort(cuts);
        int[] countsPerBox = {
            cuts[0],
            cuts[1] - cuts[0],
            cuts[2] - cuts[1],
            totalCrates - cuts[2]
        };

        // 3. Array paralel prosedural untuk 16 crate (tanpa class / object custom)
        final String[] crateExpr = new String[totalCrates];
        final int[] crateTargetVal = new int[totalCrates];
        final boolean[] cratePlaced = new boolean[totalCrates];
        final String[] usedExpressions = new String[totalCrates];
        int idx = 0;

        for (int b = 0; b < boxCount; b++) {
            int ans = boxAnswers[b];
            for (int q = 0; q < countsPerBox[b]; q++) {
                String expr = ans + " + 0";
                for (int attempt = 0; attempt < 50; attempt++) {
                    String[] built = buildDominoExpression(ans, difficulty);
                    String candidateExpr = built[0];
                    boolean alreadyUsed = false;
                    for (int u = 0; u < idx; u++) {
                        if (candidateExpr.equals(usedExpressions[u])) {
                            alreadyUsed = true;
                            break;
                        }
                    }
                    if (!alreadyUsed) {
                        expr = candidateExpr;
                        break;
                    }
                }
                usedExpressions[idx] = expr;
                crateExpr[idx] = expr;
                crateTargetVal[idx] = ans;
                idx++;
            }
        }

        // Acak urutan ke-16 crate di bagian bawah
        for (int i = totalCrates - 1; i > 0; i--) {
            int j = randomNumber(0, i);
            String tmpE = crateExpr[i];
            crateExpr[i] = crateExpr[j];
            crateExpr[j] = tmpE;

            int tmpV = crateTargetVal[i];
            crateTargetVal[i] = crateTargetVal[j];
            crateTargetVal[j] = tmpV;
        }

        final int[] lives = {3};
        final int[] placedTotal = {0};
        final int[] selectedCrateIdx = {-1};
        final int[] storedCountInBox = new int[boxCount];
        final String[] storedHistoryInBox = {"", "", "", ""};

        // HEADER ATAS: INSTRUKSI & NYAWA (TOTAL 3)
        JPanel topBar = new JPanel(new BorderLayout(10, 4));
        topBar.setBackground(dungeonPanelBg);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(dungeonGoldBorder, 2),
            BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));

        JLabel instructionLbl = new JLabel("CRATE QUEST (" + difficulty + ") - Instruksi: Masukan crate ke kotak yang benar");
        instructionLbl.setFont(new Font("Arial", Font.BOLD, 17));
        instructionLbl.setForeground(dungeonGoldText);

        JLabel statusLbl = new JLabel("LIVES: ♥ ♥ ♥ (3/3)   |   CRATE MASUK: 0 / 16");
        statusLbl.setFont(new Font("Arial", Font.BOLD, 16));
        statusLbl.setForeground(new Color(255, 110, 110));

        topBar.add(instructionLbl, BorderLayout.WEST);
        topBar.add(statusLbl, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // AREA TENGAH: 4 KOTAK BESAR MODEL DUNGEON DI ATAS & 16 CRATE KAYU DI BAWAH
        JPanel mainArea = new JPanel(new GridLayout(2, 1, 0, 12));
        mainArea.setBackground(dungeonBgOuter);

        // --- PANEL ATAS: 4 KOTAK TARGET MODEL BACK DUNGEON ---
        JPanel upperDungeonRow = new JPanel(new GridLayout(1, 4, 14, 0));
        upperDungeonRow.setBackground(dungeonBgOuter);
        upperDungeonRow.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(dungeonGoldBorder, 2),
            " 4 KOTAK JAWABAN DUNGEON (Klik crate kayu di bawah, lalu klik kotak tujuan di sini) ",
            0, 0, new Font("Arial", Font.BOLD, 13), dungeonGoldText
        ));

        final JLabel[] boxCountLabels = new JLabel[boxCount];
        final JLabel[] boxStoredLabels = new JLabel[boxCount];
        final JButton[] crateButtons = new JButton[totalCrates];

        for (int b = 0; b < boxCount; b++) {
            final int boxIdx = b;

            JPanel dungeonVault = new JPanel(new BorderLayout(4, 6));
            dungeonVault.setBackground(new Color(28, 20, 56));
            dungeonVault.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(dungeonGoldBorder, 3),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            dungeonVault.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JPanel vaultHeader = new JPanel(new BorderLayout());
            vaultHeader.setOpaque(false);
            JLabel vaultName = new JLabel("DUNGEON CARGO #" + (b + 1));
            vaultName.setFont(new Font("Arial", Font.BOLD, 12));
            vaultName.setForeground(dungeonGoldText);

            JLabel countLbl = new JLabel("Terisi: 0");
            countLbl.setFont(new Font("Arial", Font.BOLD, 12));
            countLbl.setForeground(new Color(134, 239, 172));
            boxCountLabels[b] = countLbl;

            vaultHeader.add(vaultName, BorderLayout.WEST);
            vaultHeader.add(countLbl, BorderLayout.EAST);

            JLabel answerBigLbl = new JLabel(String.valueOf(boxAnswers[b]), SwingConstants.CENTER);
            answerBigLbl.setFont(new Font("Arial", Font.BOLD, 42));
            answerBigLbl.setForeground(new Color(254, 240, 138));

            JLabel storedLbl = new JLabel("<html><div style='text-align:center;color:#cbd5e1;'>Klik untuk masukkan crate</div></html>", SwingConstants.CENTER);
            storedLbl.setFont(new Font("Arial", Font.BOLD, 11));
            boxStoredLabels[b] = storedLbl;

            dungeonVault.add(vaultHeader, BorderLayout.NORTH);
            dungeonVault.add(answerBigLbl, BorderLayout.CENTER);
            dungeonVault.add(storedLbl, BorderLayout.SOUTH);

            dungeonVault.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int cIdx = selectedCrateIdx[0];
                    if (cIdx < 0 || cratePlaced[cIdx]) {
                        JOptionPane.showMessageDialog(panel, "Pilih salah satu crate kayu di bagian bawah terlebih dahulu!");
                        return;
                    }

                    if (crateTargetVal[cIdx] == boxAnswers[boxIdx]) {
                        // Benar! Masukkan crate ke kotak dungeon
                        cratePlaced[cIdx] = true;
                        placedTotal[0]++;
                        storedCountInBox[boxIdx]++;
                        if (storedHistoryInBox[boxIdx].isEmpty()) {
                            storedHistoryInBox[boxIdx] = crateExpr[cIdx];
                        } else {
                            storedHistoryInBox[boxIdx] += " | " + crateExpr[cIdx];
                        }

                        boxCountLabels[boxIdx].setText("Terisi: " + storedCountInBox[boxIdx]);
                        boxStoredLabels[boxIdx].setText(
                            "<html><div style='text-align:center;color:#86efac;'>" + storedHistoryInBox[boxIdx] + "</div></html>"
                        );

                        crateButtons[cIdx].setEnabled(false);
                        crateButtons[cIdx].setVisible(false);
                        selectedCrateIdx[0] = -1;

                        String hearts = "";
                        for (int l = 0; l < lives[0]; l++) hearts += "♥ ";
                        statusLbl.setText("LIVES: " + hearts.trim() + " (" + lives[0] + "/3)   |   CRATE MASUK: " + placedTotal[0] + " / 16");

                        if (placedTotal[0] == totalCrates) {
                            JOptionPane.showMessageDialog(panel, "Selamat! Seluruh 16 crate berhasil dimasukkan ke kotak dungeon yang benar!");
                            finishMinigame(true, "Crate Quest berhasil diselesaikan!");
                        }
                    } else {
                        // Salah! Kurangi 1 nyawa
                        lives[0]--;
                        selectedCrateIdx[0] = -1;
                        for (int k = 0; k < totalCrates; k++) {
                            if (!cratePlaced[k] && crateButtons[k] != null) {
                                crateButtons[k].setBackground(woodBase);
                                crateButtons[k].setBorder(BorderFactory.createCompoundBorder(
                                    BorderFactory.createLineBorder(new Color(56, 30, 12), 2),
                                    BorderFactory.createLineBorder(new Color(176, 114, 58), 4)
                                ));
                            }
                        }

                        if (lives[0] <= 0) {
                            statusLbl.setText("LIVES: HABIS (0/3)");
                            handleChallengeFailure(panel, 1, "Crate salah kotak 3 kali! Nyawa habis (0/3) pada Crate Quest.");
                        } else {
                            String hearts = "";
                            for (int l = 0; l < lives[0]; l++) hearts += "♥ ";
                            statusLbl.setText("LIVES: " + hearts.trim() + " (" + lives[0] + "/3)   |   CRATE MASUK: " + placedTotal[0] + " / 16");
                            JOptionPane.showMessageDialog(panel, "Salah kotak! Nyawa berkurang 1 (Sisa nyawa: " + lives[0] + "/3).");
                        }
                    }
                }
            });

            upperDungeonRow.add(dungeonVault);
        }

        // --- PANEL BAWAH: 16 KOTAK CRATE KAYU ---
        JPanel lowerCratesGrid = new JPanel(new GridLayout(2, 8, 10, 10));
        lowerCratesGrid.setBackground(dungeonPanelBg);
        lowerCratesGrid.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(dungeonGoldBorder, 2),
                " 16 CRATE KAYU OPERASI MATEMATIKA (Pilih crate kayu lalu klik kotak dungeon di atas) ",
                0, 0, new Font("Arial", Font.BOLD, 13), dungeonGoldText
            ),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        for (int i = 0; i < totalCrates; i++) {
            final int cIdx = i;

            JButton crateBtn = new JButton("<html><div style='text-align:center;'>" + crateExpr[i] + "</div></html>");
            crateBtn.setFont(new Font("Arial", Font.BOLD, 13));
            crateBtn.setForeground(Color.WHITE);
            crateBtn.setBackground(woodBase);
            crateBtn.setOpaque(true);
            crateBtn.setFocusPainted(false);
            crateBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(56, 30, 12), 2),
                BorderFactory.createLineBorder(woodLight, 4)
            ));
            crateBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            crateBtn.addActionListener(e -> {
                if (cratePlaced[cIdx]) return;
                selectedCrateIdx[0] = (selectedCrateIdx[0] == cIdx) ? -1 : cIdx;
                for (int k = 0; k < totalCrates; k++) {
                    if (!cratePlaced[k] && crateButtons[k] != null) {
                        boolean isSel = (selectedCrateIdx[0] == k);
                        crateButtons[k].setBackground(isSel ? new Color(185, 125, 52) : woodBase);
                        crateButtons[k].setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(isSel ? new Color(254, 240, 138) : new Color(56, 30, 12), 2),
                            BorderFactory.createLineBorder(isSel ? new Color(212, 168, 83) : woodLight, 4)
                        ));
                    }
                }
            });

            crateButtons[i] = crateBtn;
            lowerCratesGrid.add(crateBtn);
        }

        mainArea.add(upperDungeonRow);
        mainArea.add(lowerCratesGrid);
        panel.add(mainArea, BorderLayout.CENTER);

        panel.revalidate();
        panel.repaint();
    }

    static void challenge2() {
        activeChallengeNum = 1;
        if (frame != null) {
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
        playCrateQuest(challengePanels[1]);
        sceneAction.accept("Challenge2");
    }

    // ==========================================
    // CHALLENGE 3: TORTOISE & BOULDER HEIGHT PUZZLE (100% PROSEDURAL)
    // ==========================================
    static String buildHeightClueExpression(int targetVal, String difficulty) {
        if (difficulty.equals("SD")) {
            int type = randomNumber(1, 3);
            if (type == 1) {
                int a = randomNumber(2, 5);
                int b = targetVal / a;
                int rem = targetVal - a * b;
                return "(" + a + " × " + b + (rem == 0 ? "" : " + " + rem) + ") cm";
            } else if (type == 2) {
                int add = randomNumber(1, 5);
                return "(" + (targetVal + add) + " − " + add + ") cm";
            } else {
                int divisor = randomNumber(2, 5);
                return "((" + (targetVal * divisor) + " / " + divisor + ")) cm";
            }
        } else if (difficulty.equals("SMP")) {
            char varSym = randomNumber(0, 1) == 0 ? 'a' : 'b';
            int coeff = randomNumber(2, 6);
            int constant = randomNumber(5, 30);
            boolean plus = randomNumber(0, 1) == 0;
            int rhs = plus ? coeff * targetVal + constant : coeff * targetVal - constant;
            return "Nilai " + varSym + " dari " + coeff + varSym
                    + (plus ? " + " : " - ") + constant + " = " + rhs + " (cm)";
        } else {
            int pattern = randomNumber(1, 5);
            if (pattern == 1) {
                int mult = randomNumber(2, 10) * 10;
                int rem = targetVal - mult / 2;
                return "(" + mult + "·sin 30°" + (rem >= 0 ? " + " + rem : " - " + (-rem)) + ") cm";
            } else if (pattern == 2) {
                int mult = randomNumber(2, 10) * 25;
                int rem = targetVal - mult * 3 / 5;
                return "(" + mult + "·sin 37°" + (rem >= 0 ? " + " + rem : " - " + (-rem)) + ") cm";
            } else if (pattern == 3) {
                int mult = randomNumber(2, 10) * 25;
                int rem = targetVal - mult * 4 / 5;
                return "(" + mult + "·cos 37°" + (rem >= 0 ? " + " + rem : " - " + (-rem)) + ") cm";
            } else if (pattern == 4) {
                int mult = randomNumber(2, 10) * 20;
                int rem = targetVal - mult * 3 / 4;
                return "(" + mult + "·tan 37°" + (rem >= 0 ? " + " + rem : " - " + (-rem)) + ") cm";
            } else {
                int c = randomNumber(10, 50);
                return "(" + (targetVal + c) + "·tan 45° - " + c + ") cm";
            }
        }
    }

    static void drawTurtleObject(Graphics2D g2, int x, int y, int w, int h) {
        // Kaki depan & belakang
        g2.setColor(new Color(92, 138, 72));
        g2.fillRoundRect(x + (int)(w * 0.16), y + (int)(h * 0.62), (int)(w * 0.16), (int)(h * 0.36), 8, 8);
        g2.fillRoundRect(x + (int)(w * 0.52), y + (int)(h * 0.62), (int)(w * 0.16), (int)(h * 0.36), 8, 8);
        g2.setColor(new Color(25, 35, 20));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x + (int)(w * 0.16), y + (int)(h * 0.62), (int)(w * 0.16), (int)(h * 0.36), 8, 8);
        g2.drawRoundRect(x + (int)(w * 0.52), y + (int)(h * 0.62), (int)(w * 0.16), (int)(h * 0.36), 8, 8);

        // Ekor kecil di kiri
        int[] tailX = {x + (int)(w * 0.12), x + 2, x + (int)(w * 0.14)};
        int[] tailY = {y + (int)(h * 0.56), y + (int)(h * 0.64), y + (int)(h * 0.68)};
        g2.setColor(new Color(110, 160, 86));
        g2.fillPolygon(tailX, tailY, 3);
        g2.setColor(new Color(25, 35, 20));
        g2.drawPolygon(tailX, tailY, 3);

        // Leher & Kepala di kanan (puncak atas kepala menyentuh y tepat!)
        g2.setColor(new Color(122, 178, 95));
        g2.fillRoundRect(x + (int)(w * 0.66), y + (int)(h * 0.22), (int)(w * 0.16), (int)(h * 0.32), 8, 8);
        g2.fillOval(x + (int)(w * 0.70), y, (int)(w * 0.28), (int)(h * 0.36));
        g2.setColor(new Color(25, 35, 20));
        g2.drawOval(x + (int)(w * 0.70), y, (int)(w * 0.28), (int)(h * 0.36));

        // Mata kura-kura
        g2.fillOval(x + (int)(w * 0.87), y + (int)(h * 0.10), 5, 5);

        // Tempurung (Carapace) kura-kura
        g2.setColor(new Color(168, 128, 72));
        g2.fillArc(x + (int)(w * 0.08), y + (int)(h * 0.18), (int)(w * 0.66), (int)(h * 0.96), 0, 180);
        g2.setColor(new Color(25, 35, 20));
        g2.drawArc(x + (int)(w * 0.08), y + (int)(h * 0.18), (int)(w * 0.66), (int)(h * 0.96), 0, 180);

        // Pinggiran bawah tempurung
        g2.setColor(new Color(218, 184, 122));
        g2.fillRoundRect(x + (int)(w * 0.06), y + (int)(h * 0.60), (int)(w * 0.70), (int)(h * 0.14), 8, 8);
        g2.setColor(new Color(25, 35, 20));
        g2.drawRoundRect(x + (int)(w * 0.06), y + (int)(h * 0.60), (int)(w * 0.70), (int)(h * 0.14), 8, 8);

        // Pola garis segi enam tempurung
        g2.drawLine(x + (int)(w * 0.28), y + (int)(h * 0.22), x + (int)(w * 0.24), y + (int)(h * 0.60));
        g2.drawLine(x + (int)(w * 0.52), y + (int)(h * 0.22), x + (int)(w * 0.56), y + (int)(h * 0.60));
        g2.drawLine(x + (int)(w * 0.26), y + (int)(h * 0.40), x + (int)(w * 0.54), y + (int)(h * 0.40));
    }

    static void drawBoulderObject(Graphics2D g2, int x, int y, int w, int h) {
        // Badan utama batu besar dungeon (puncak rata di y, dasar di y + h)
        int[] mainX = {
            x,
            x + (int)(w * 0.08),
            x + (int)(w * 0.22),
            x + (int)(w * 0.76),
            x + (int)(w * 0.90),
            x + w
        };
        int[] mainY = {
            y + h,
            y + (int)(h * 0.24),
            y,
            y,
            y + (int)(h * 0.20),
            y + h
        };
        g2.setColor(new Color(98, 102, 114));
        g2.fillPolygon(mainX, mainY, 6);

        // Sisi bayangan kanan batu
        int[] shadeX = {
            x + (int)(w * 0.58),
            x + (int)(w * 0.76),
            x + (int)(w * 0.90),
            x + w,
            x + (int)(w * 0.66)
        };
        int[] shadeY = {
            y,
            y,
            y + (int)(h * 0.20),
            y + h,
            y + h
        };
        g2.setColor(new Color(72, 76, 88));
        g2.fillPolygon(shadeX, shadeY, 5);

        g2.setColor(new Color(24, 24, 34));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawPolygon(mainX, mainY, 6);

        // Bongkahan batu kecil di kaki kiri & tengah
        int[] subLeftX = {x, x + (int)(w * 0.05), x + (int)(w * 0.26), x + (int)(w * 0.30)};
        int[] subLeftY = {y + h, y + (int)(h * 0.66), y + (int)(h * 0.62), y + h};
        g2.setColor(new Color(118, 122, 134));
        g2.fillPolygon(subLeftX, subLeftY, 4);
        g2.setColor(new Color(24, 24, 34));
        g2.drawPolygon(subLeftX, subLeftY, 4);

        int[] subMidX = {x + (int)(w * 0.44), x + (int)(w * 0.50), x + (int)(w * 0.70), x + (int)(w * 0.75)};
        int[] subMidY = {y + h, y + (int)(h * 0.78), y + (int)(h * 0.76), y + h};
        g2.setColor(new Color(84, 88, 98));
        g2.fillPolygon(subMidX, subMidY, 4);
        g2.setColor(new Color(24, 24, 34));
        g2.drawPolygon(subMidX, subMidY, 4);

        // Rumput dungeon di dasar batu
        g2.setColor(new Color(62, 168, 72));
        for (int gx = x + 12; gx < x + w - 12; gx += 18) {
            g2.drawLine(gx, y + h, gx - 4, y + h - 14);
            g2.drawLine(gx + 3, y + h, gx + 2, y + h - 18);
            g2.drawLine(gx + 6, y + h, gx + 9, y + h - 12);
        }
    }

    static void drawScaleRuler(Graphics2D g2, int x, int yTop, int yBottom, String labelText, Color accentColor) {
        g2.setColor(accentColor);
        g2.setStroke(new BasicStroke(2.2f));

        // Garis batas horizontal atas & bawah
        g2.drawLine(x - 32, yTop, x + 20, yTop);
        g2.drawLine(x - 32, yBottom, x + 20, yBottom);

        // Garis utama vertikal penggaris
        g2.drawLine(x, yTop, x, yBottom);

        // Garis skala ukuran penggaris (ticks)
        for (int sy = yTop + 12; sy < yBottom - 8; sy += 12) {
            int tickLen = ((sy - yTop) % 24 == 0) ? 9 : 4;
            g2.drawLine(x - tickLen, sy, x, sy);
        }

        // Ujung panah atas
        int[] topArrowX = {x, x - 5, x + 5};
        int[] topArrowY = {yTop, yTop + 10, yTop + 10};
        g2.fillPolygon(topArrowX, topArrowY, 3);

        // Ujung panah bawah
        int[] botArrowX = {x, x - 5, x + 5};
        int[] botArrowY = {yBottom, yBottom - 10, yBottom - 10};
        g2.fillPolygon(botArrowX, botArrowY, 3);

        // Kotak label persamaan di samping penggaris
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(labelText);
        int boxW = textW + 20;
        int boxH = 28;
        int boxX = x + 12;
        int boxY = (yTop + yBottom) / 2 - boxH / 2;

        g2.setColor(new Color(20, 15, 42, 240));
        g2.fillRoundRect(boxX, boxY, boxW, boxH, 8, 8);
        g2.setColor(accentColor);
        g2.drawRoundRect(boxX, boxY, boxW, boxH, 8, 8);

        g2.setColor(Color.WHITE);
        g2.drawString(labelText, boxX + 10, boxY + 19);
    }

    static void playTortoiseBoulderPuzzle(JPanel panel) {
        lastMinigameSuccess = false;
        panel.removeAll();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBackground(new Color(13, 10, 28));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        final String difficulty = currentDifficulty[0];

        // Randomize angka langsung di dalam cabang difficulty masing-masing.
        final int turtleHeight;
        final int rockExtraHeight;

        if (difficulty.equals("SD")) {
            turtleHeight = randomNumber(5, 20);
            rockExtraHeight = randomNumber(10, 40);
        } else if (difficulty.equals("SMP")) {
            turtleHeight = randomNumber(15, 55);
            rockExtraHeight = randomNumber(90, 210);
        } else {
            turtleHeight = randomNumber(25, 80);
            rockExtraHeight = randomNumber(120, 300);
        }

        final int rockHeight = turtleHeight + rockExtraHeight;
        final int leftTotalHeight = rockHeight + turtleHeight;  // H1 = Batu + Kura-kura
        final int rightDiffHeight = rockHeight - turtleHeight;  // H2 = Batu - Kura-kura

        // Ubah angka ketinggian menjadi persamaan acak sesuai level (SD, SMP, SMA)
        final String leftClueExpr = buildHeightClueExpression(leftTotalHeight, difficulty);
        final String rightClueExpr = buildHeightClueExpression(rightDiffHeight, difficulty);

        // Yang ditanyakan selalu tinggi Kura-Kura (Turtle)
        final int correctAnswer = turtleHeight;
        final String targetObjectName = "KURA-KURA";

        final int[] lives = {3};
        final Color dungeonPanelBg = new Color(24, 18, 48);
        final Color dungeonGoldBorder = new Color(212, 168, 83);
        final Color dungeonGoldText = new Color(255, 224, 140);

        // HEADER ATAS
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(dungeonPanelBg);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(dungeonGoldBorder, 2),
            BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));

        JLabel titleLbl = new JLabel("⚔ QUEST 3: TEKA-TEKI TINGGI KURA-KURA — TINGKAT " + difficulty + " ⚔");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 18));
        titleLbl.setForeground(dungeonGoldText);

        JLabel livesLbl = new JLabel("LIVES: ♥ ♥ ♥ (3/3)");
        livesLbl.setFont(new Font("Arial", Font.BOLD, 16));
        livesLbl.setForeground(new Color(255, 110, 110));

        topBar.add(titleLbl, BorderLayout.WEST);
        topBar.add(livesLbl, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // KANVAS ILUSTRASI VISUAL 2D ASET TURTLE, BOULDER, DIAGRAM & SCALE RULER
        JPanel diagramCanvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Latar dungeon gradasi gelap
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(26, 19, 52),
                    0, getHeight(), new Color(12, 9, 26)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Pola batu dinding dungeon halus
                g2.setColor(new Color(255, 255, 255, 10));
                for (int gx = 0; gx < getWidth(); gx += 54) {
                    g2.drawLine(gx, 0, gx, getHeight());
                }
                for (int gy = 0; gy < getHeight(); gy += 54) {
                    g2.drawLine(0, gy, getWidth(), gy);
                }

                int w = getWidth();
                int h = getHeight();

                // Judul pertanyaan besar di atas kanvas
                g2.setFont(new Font("Arial", Font.BOLD, 26));
                g2.setColor(dungeonGoldText);
                String qTitle = "Berapa tinggi " + targetObjectName + "?";
                int qTitleW = g2.getFontMetrics().stringWidth(qTitle);
                g2.drawString(qTitle, (w - qTitleW) / 2, 42);

                // Garis tanah utama tempat batu berpijak
                int groundY = (int)(h * 0.72);
                g2.setColor(dungeonGoldBorder);
                g2.setStroke(new BasicStroke(3f));
                g2.drawLine((int)(w * 0.08), groundY, (int)(w * 0.92), groundY);

                int rockW = 145;
                int rockH = 185;
                int turtleW = 84;
                int turtleH = 54;

                // --- SISI KIRI: BOULDER + TURTLE DI ATASNYA + SCALE RULER H1 ---
                int leftRockX = (int)(w * 0.16);
                int leftRockY = groundY - rockH;
                drawBoulderObject(g2, leftRockX, leftRockY, rockW, rockH);

                int leftTurtleX = leftRockX + (rockW - turtleW) / 2;
                int leftTurtleY = leftRockY - turtleH;
                drawTurtleObject(g2, leftTurtleX, leftTurtleY, turtleW, turtleH);

                g2.setFont(new Font("Arial", Font.BOLD, 14));
                drawScaleRuler(
                    g2,
                    leftRockX + rockW + 24,
                    leftTurtleY,
                    groundY,
                    "H₁ = " + leftClueExpr,
                    new Color(56, 189, 248)
                );

                // --- SISI KANAN: BOULDER DI TANAH + TURTLE DI SAMPINGNYA + SCALE RULER H2 ---
                int rightRockX = (int)(w * 0.54);
                int rightRockY = groundY - rockH;
                drawBoulderObject(g2, rightRockX, rightRockY, rockW, rockH);

                int rightTurtleX = rightRockX + rockW + 8;
                int rightTurtleY = groundY - turtleH;
                drawTurtleObject(g2, rightTurtleX, rightTurtleY, turtleW, turtleH);

                g2.setFont(new Font("Arial", Font.BOLD, 14));
                drawScaleRuler(
                    g2,
                    rightTurtleX + turtleW + 18,
                    rightRockY,
                    rightTurtleY,
                    "H₂ = " + rightClueExpr,
                    new Color(251, 191, 36)
                );

                // --- BAGIAN BAWAH TENGAH: PREVIEW TURTLE YANG DITANYAKAN (? cm) ---
                int previewCenterX = w / 2 - 40;
                int previewBottomY = h - 22;
                g2.setFont(new Font("Arial", Font.BOLD, 15));

                int pTurtleY = previewBottomY - turtleH;
                drawTurtleObject(g2, previewCenterX, pTurtleY, turtleW, turtleH);
                drawScaleRuler(
                    g2,
                    previewCenterX + turtleW + 22,
                    pTurtleY,
                    previewBottomY,
                    "? cm",
                    new Color(134, 239, 172)
                );

                g2.dispose();
            }
        };
        diagramCanvas.setBorder(BorderFactory.createLineBorder(dungeonGoldBorder, 2));
        panel.add(diagramCanvas, BorderLayout.CENTER);

        // PANEL INPUT JAWABAN DI BAGIAN BAWAH
        JPanel bottomInputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 10));
        bottomInputPanel.setBackground(dungeonPanelBg);
        bottomInputPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(dungeonGoldBorder, 2),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));

        JLabel promptLbl = new JLabel("Masukkan Tinggi " + targetObjectName + " (dalam cm):");
        promptLbl.setFont(new Font("Arial", Font.BOLD, 16));
        promptLbl.setForeground(Color.WHITE);

        JTextField answerInput = new JTextField(10);
        answerInput.setFont(new Font("Arial", Font.BOLD, 18));
        answerInput.setHorizontalAlignment(JTextField.CENTER);

        JButton submitBtn = new JButton("Jawab");
        submitBtn.setFont(new Font("Arial", Font.BOLD, 16));
        submitBtn.setBackground(new Color(212, 168, 83));
        submitBtn.setForeground(new Color(18, 14, 38));
        submitBtn.setFocusPainted(false);

        bottomInputPanel.add(promptLbl);
        bottomInputPanel.add(answerInput);
        bottomInputPanel.add(submitBtn);
        panel.add(bottomInputPanel, BorderLayout.SOUTH);

        Runnable checkHeightAnswer = () -> {
            String raw = answerInput.getText().trim().replace("cm", "").trim();
            try {
                int userVal = Integer.parseInt(raw);
                if (userVal == correctAnswer) {
                    JOptionPane.showMessageDialog(
                        panel,
                        "Benar! Tinggi " + targetObjectName + " adalah " + correctAnswer + " cm.\n"
                        + "(H₁ = " + leftTotalHeight + " cm, H₂ = " + rightDiffHeight + " cm)",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    finishMinigame(true, "Teka-teki Kura-Kura & Batu selesai!");
                } else {
                    lives[0]--;
                    if (lives[0] <= 0) {
                        livesLbl.setText("LIVES: HABIS (0/3)");
                        handleChallengeFailure(panel, 2, "Jawaban salah! Nyawa habis (0/3). Jawaban benar: " + correctAnswer + " cm.");
                    } else {
                        String hearts = "";
                        for (int l = 0; l < lives[0]; l++) hearts += "♥ ";
                        livesLbl.setText("LIVES: " + hearts.trim() + " (" + lives[0] + "/3)");
                        JOptionPane.showMessageDialog(
                            panel,
                            "Jawaban belum tepat! Sisa nyawa: " + lives[0] + "/3.",
                            "Coba Lagi",
                            JOptionPane.WARNING_MESSAGE
                        );
                        answerInput.setText("");
                        answerInput.requestFocusInWindow();
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    panel,
                    "Masukkan angka bulat tinggi dalam satuan cm!",
                    "Format Salah",
                    JOptionPane.WARNING_MESSAGE
                );
            }
        };

        submitBtn.addActionListener(e -> checkHeightAnswer.run());
        answerInput.addActionListener(e -> checkHeightAnswer.run());

        panel.revalidate();
        panel.repaint();
    }

    static void challenge3() {
        activeChallengeNum = 2;
        if (frame != null) {
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
        playTortoiseBoulderPuzzle(challengePanels[2]);
        sceneAction.accept("Challenge3");
    }

    // ==========================================
    // CHALLENGE 4: DERET ARITMATIKA / GEOMETRI (PROSEDURAL / NON-OOP)
    // ==========================================
    static String buildSequenceClueTerm(int targetVal, String difficulty) {
        if (difficulty.equals("SD")) {
            // SD: hanya penjumlahan/pengurangan sederhana pada nilai suku.
            int add = randomNumber(1, 5);
            if (randomNumber(0, 1) == 0) {
                return (targetVal + add) + " - " + add;
            }
            return (targetVal - add) + " + " + add;
        } else if (difficulty.equals("SMP")) {
            int pattern = randomNumber(1, 4);
            if (pattern == 1) {
                int base = randomNumber(2, 6);
                int exponent = randomNumber(2, 3);
                int power = (int)Math.pow(base, exponent);
                int diff = targetVal - power;
                return base + "^" + exponent + (diff == 0 ? "" : (diff > 0 ? " + " + diff : " - " + (-diff)));
            } else if (pattern == 2) {
                int x = randomNumber(2, 8);
                int y = randomNumber(2, 8);
                int rem = targetVal - x * y;
                return "xy" + (rem == 0 ? "" : (rem > 0 ? " + " + rem : " - " + (-rem)))
                        + " (x=" + x + ", y=" + y + ")";
            } else if (pattern == 3) {
                int x = randomNumber(2, 7);
                int rem = targetVal - x * x;
                return "x^2" + (rem == 0 ? "" : (rem > 0 ? " + " + rem : " - " + (-rem))) + " (x=" + x + ")";
            } else {
                int a = randomNumber(2, 8);
                int b = randomNumber(2, 8);
                int rem = targetVal - a * b;
                return a + " × " + b + (rem == 0 ? "" : (rem > 0 ? " + " + rem : " - " + (-rem)));
            }
        } else {
            int pattern = randomNumber(1, 6);
            if (pattern == 1) {
                int m = randomNumber(1, 10) * 2;
                int diff = targetVal - m / 2;
                return m + "·sin 30°" + (diff == 0 ? "" : (diff > 0 ? "+" + diff : "-" + (-diff)));
            } else if (pattern == 2) {
                int m = randomNumber(1, 10) * 2;
                int diff = targetVal - m / 2;
                return m + "·cos 60°" + (diff == 0 ? "" : (diff > 0 ? "+" + diff : "-" + (-diff)));
            } else if (pattern == 3) {
                int m = randomNumber(1, 10);
                int diff = targetVal - m;
                return m + "·tan 45°" + (diff == 0 ? "" : (diff > 0 ? "+" + diff : "-" + (-diff)));
            } else if (pattern == 4) {
                int m = randomNumber(1, 8) * 5;
                int diff = targetVal - m * 3 / 5;
                return m + "·sin 37°" + (diff == 0 ? "" : (diff > 0 ? "+" + diff : "-" + (-diff)));
            } else if (pattern == 5) {
                int m = randomNumber(1, 8) * 5;
                int diff = targetVal - m * 4 / 5;
                return m + "·cos 37°" + (diff == 0 ? "" : (diff > 0 ? "+" + diff : "-" + (-diff)));
            } else {
                int m = randomNumber(1, 8) * 4;
                int diff = targetVal - m * 3 / 4;
                return m + "·tan 37°" + (diff == 0 ? "" : (diff > 0 ? "+" + diff : "-" + (-diff)));
            }
        }
    }

    static void playSequenceBoxPuzzle(JPanel panel) {
        lastMinigameSuccess = false;
        panel.removeAll();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBackground(new Color(13, 10, 28));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        final String difficulty = currentDifficulty[0];
        final int totalTerms = 10; // Total 10 suku & 10 kotak input di bawah
        final int[] sequenceValues = new int[totalTerms];
        final String[] upperDisplayTerms = new String[totalTerms];
        final boolean[] isHiddenSlot = new boolean[totalTerms];

        // 1. Tentukan jenis barisan dan angka hanya setelah difficulty diketahui.
        boolean isGeometric;

        if (difficulty.equals("SD")) {
            // SD: penjumlahan kecil atau perkalian 2.
            isGeometric = randomNumber(0, 3) == 3;
            if (isGeometric) {
                int firstTerm = 1;
                for (int i = 0; i < totalTerms; i++) {
                    sequenceValues[i] = firstTerm * (int)Math.pow(2, i);
                }
            } else {
                int diff = randomNumber(1, 4);
                int firstTerm = randomNumber(5, 20);
                for (int i = 0; i < totalTerms; i++) {
                    sequenceValues[i] = firstTerm + i * diff;
                }
            }
        } else if (difficulty.equals("SMP")) {
            isGeometric = randomNumber(0, 1) == 1;
            if (isGeometric) {
                int firstTerm = randomNumber(2, 5);
                for (int i = 0; i < totalTerms; i++) {
                    sequenceValues[i] = firstTerm * (int)Math.pow(2, i);
                }
            } else {
                int diff = randomNumber(3, 10);
                int firstTerm = randomNumber(10, 40);
                for (int i = 0; i < totalTerms; i++) {
                    sequenceValues[i] = firstTerm + i * diff;
                }
            }
        } else {
            isGeometric = randomNumber(0, 1) == 1;
            if (isGeometric) {
                int firstTerm = randomNumber(2, 4);
                int ratio = randomNumber(3, 4);
                for (int i = 0; i < totalTerms; i++) {
                    sequenceValues[i] = firstTerm * (int)Math.pow(ratio, i);
                }
            } else {
                int diff = randomNumber(5, 16);
                if (randomNumber(0, 1) == 1) {
                    int firstTerm = randomNumber(20, 80);
                    for (int i = 0; i < totalTerms; i++) {
                        sequenceValues[i] = firstTerm + i * diff;
                    }
                } else {
                    int firstTerm = randomNumber(150, 250);
                    for (int i = 0; i < totalTerms; i++) {
                        sequenceValues[i] = firstTerm - i * diff;
                    }
                }
            }
        }
        final boolean isGeometricFinal = isGeometric;

        // 2. Pilih satu pasangan suku bersebelahan yang selalu terlihat sebagai angka.
        // Contoh: 1, ..., ..., 16, 25. Pasangan ini membantu pemain mengenali pola.
        final int hintPairStart = randomNumber(0, totalTerms - 2);

        // Pilih 5-7 kotak kosong, tetapi jangan sembunyikan pasangan hint.
        int missingCount = randomNumber(5, 7);
        int hiddenAssigned = 0;
        while (hiddenAssigned < missingCount) {
            int candidateIdx = randomNumber(0, totalTerms - 1);
            boolean isHintPair = candidateIdx == hintPairStart
                    || candidateIdx == hintPairStart + 1;

            if (!isHintPair && !isHiddenSlot[candidateIdx]) {
                isHiddenSlot[candidateIdx] = true;
                hiddenAssigned++;
            }
        }

        // 3. Bangun tampilan. Pasangan hint selalu ditampilkan sebagai angka asli.
        for (int i = 0; i < totalTerms; i++) {
            if (i == hintPairStart || i == hintPairStart + 1) {
                upperDisplayTerms[i] = String.valueOf(sequenceValues[i]);
            } else if (isHiddenSlot[i]) {
                upperDisplayTerms[i] = ".....";
            } else if (randomNumber(1, 100) <= 65) {
                upperDisplayTerms[i] = buildSequenceClueTerm(sequenceValues[i], difficulty);
            } else {
                upperDisplayTerms[i] = String.valueOf(sequenceValues[i]);
            }
        }

        final int[] lives = {3};
        final Color dungeonPanelBg = new Color(24, 18, 48);
        final Color dungeonGoldBorder = new Color(212, 168, 83);
        final Color dungeonGoldText = new Color(255, 224, 140);

        // HEADER ATAS
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(dungeonPanelBg);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(dungeonGoldBorder, 2),
            BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));

        JLabel titleLbl = new JLabel("⚔ QUEST 4: DERET ARITMATIKA / GEOMETRI — TINGKAT " + difficulty + " ⚔");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 18));
        titleLbl.setForeground(dungeonGoldText);

        JLabel livesLbl = new JLabel("LIVES: ♥ ♥ ♥ (3/3)");
        livesLbl.setFont(new Font("Arial", Font.BOLD, 16));
        livesLbl.setForeground(new Color(255, 110, 110));

        topBar.add(titleLbl, BorderLayout.WEST);
        topBar.add(livesLbl, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // AREA TENGAH: CLUE, DERET ATAS, DAN 6 KOTAK INPUT HASIL AKHIR DI BAWAH
        JPanel centerContainer = new JPanel(new BorderLayout(0, 14));
        centerContainer.setBackground(new Color(18, 14, 38));
        centerContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(dungeonGoldBorder, 2),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        // Clue Box di bagian atas tengah (menyebutkan Aritmatika / Geometri tanpa membocorkan salah satunya)
        JPanel clueHeaderPanel = new JPanel();
        clueHeaderPanel.setLayout(new BoxLayout(clueHeaderPanel, BoxLayout.Y_AXIS));
        clueHeaderPanel.setOpaque(false);

        JLabel clueBadge = new JLabel("CLUE: Barisan ini adalah BARISAN ARITMATIKA atau BARISAN GEOMETRI!");
        clueBadge.setFont(new Font("Arial", Font.BOLD, 16));
        clueBadge.setForeground(new Color(125, 211, 252));
        clueBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subInstr = new JLabel("Ketik hasil akhir angka setiap suku (termasuk " + missingCount + " bagian '.....') ke dalam 10 kotak di bawah sesuai urutan!");
        subInstr.setFont(new Font("Arial", Font.PLAIN, 14));
        subInstr.setForeground(new Color(226, 232, 240));
        subInstr.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Panel Tengah: Tampilan Barisan Atas + 10 Kotak Input Tegak sejajar dalam 1 grid kolom presisi
        JPanel sequenceWorkArea = new JPanel(new GridBagLayout());
        sequenceWorkArea.setOpaque(false);
        GridBagConstraints gbcSeq = new GridBagConstraints();
        gbcSeq.gridx = 0;
        gbcSeq.gridy = 0;
        gbcSeq.insets = new Insets(10, 6, 14, 6);

        // 10 Kolom Sejajar: Setiap kolom berisi [Suku Atas / '.....'] tepat di atas [Label U_i] dan [Kotak Input]
        JPanel alignedColumnsRow = new JPanel(new GridLayout(1, totalTerms, 8, 0));
        alignedColumnsRow.setOpaque(false);

        final JTextField[] answerBoxes = new JTextField[totalTerms];
        final JLabel[] noteLabels = new JLabel[totalTerms];

        for (int i = 0; i < totalTerms; i++) {
            JPanel singleCol = new JPanel();
            singleCol.setLayout(new BoxLayout(singleCol, BoxLayout.Y_AXIS));
            singleCol.setOpaque(false);

            // Bagian Atas Kolom: Suku barisan atau '.....' tepat berada di atas kotak
            String termText = upperDisplayTerms[i] + (i < totalTerms - 1 ? " ," : "");
            JLabel topTermLbl = new JLabel(
                "<html><div style='text-align:center;width:82px;'>" + termText + "</div></html>",
                SwingConstants.CENTER
            );
            topTermLbl.setFont(new Font("Arial", Font.BOLD, 14));
            topTermLbl.setForeground(isHiddenSlot[i] ? new Color(251, 191, 36) : Color.WHITE);
            topTermLbl.setPreferredSize(new Dimension(92, 42));
            topTermLbl.setMaximumSize(new Dimension(92, 42));
            topTermLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

            // Penanda suku (U1, U2, ..., U10)
            JLabel idxTop = new JLabel("U" + (i + 1) + (i < totalTerms - 1 ? "," : ""), SwingConstants.CENTER);
            idxTop.setFont(new Font("Arial", Font.BOLD, 12));
            idxTop.setForeground(dungeonGoldText);
            idxTop.setAlignmentX(Component.CENTER_ALIGNMENT);

            // Kotak persegi panjang berdiri tepat di bawah suku atas
            JTextField boxField = new JTextField();
            boxField.setPreferredSize(new Dimension(88, 98));
            boxField.setMaximumSize(new Dimension(88, 98));
            boxField.setFont(new Font("Arial", Font.BOLD, 16));
            boxField.setHorizontalAlignment(JTextField.CENTER);
            boxField.setBackground(new Color(33, 27, 62));
            boxField.setForeground(Color.WHITE);
            boxField.setCaretColor(Color.WHITE);
            boxField.setBorder(BorderFactory.createLineBorder(dungeonGoldBorder, 3));
            boxField.setAlignmentX(Component.CENTER_ALIGNMENT);
            answerBoxes[i] = boxField;

            // Notes hasil di bawah kotak
            JLabel noteLbl = new JLabel(" ", SwingConstants.CENTER);
            noteLbl.setFont(new Font("Arial", Font.BOLD, 11));
            noteLbl.setForeground(new Color(134, 239, 172));
            noteLbl.setPreferredSize(new Dimension(92, 20));
            noteLbl.setMaximumSize(new Dimension(92, 20));
            noteLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            noteLabels[i] = noteLbl;

            singleCol.add(topTermLbl);
            singleCol.add(Box.createVerticalStrut(10));
            singleCol.add(idxTop);
            singleCol.add(Box.createVerticalStrut(4));
            singleCol.add(boxField);
            singleCol.add(Box.createVerticalStrut(4));
            singleCol.add(noteLbl);

            alignedColumnsRow.add(singleCol);
        }
        sequenceWorkArea.add(alignedColumnsRow, gbcSeq);

        // Notes ringkasan hasil akhir di bawah kotak
        gbcSeq.gridy = 1;
        gbcSeq.insets = new Insets(10, 8, 4, 8);
        final JLabel summaryNotesLbl = new JLabel("Notes Hasil: Lengkapi ke-10 kotak lalu tekan Submit.");
        summaryNotesLbl.setFont(new Font("Arial", Font.BOLD, 14));
        summaryNotesLbl.setForeground(new Color(203, 213, 225));
        sequenceWorkArea.add(summaryNotesLbl, gbcSeq);

        centerContainer.add(sequenceWorkArea, BorderLayout.CENTER);
        panel.add(centerContainer, BorderLayout.CENTER);

        // PANEL BAWAH: TOMBOL SUBMIT (Baru muncul / aktif penuh saat semua kotak sudah diisi)
        JPanel bottomSubmitBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 10));
        bottomSubmitBar.setBackground(dungeonPanelBg);
        bottomSubmitBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(dungeonGoldBorder, 2),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));

        final JButton submitBtn = new JButton("Submit");
        submitBtn.setFont(new Font("Arial", Font.BOLD, 18));
        submitBtn.setPreferredSize(new Dimension(180, 42));
        submitBtn.setBackground(new Color(212, 168, 83));
        submitBtn.setForeground(new Color(18, 14, 38));
        submitBtn.setFocusPainted(false);
        submitBtn.setVisible(false); // Muncul ketika semua 10 kotak sudah terisi lengkap

        final JLabel fillHintLbl = new JLabel("Isi semua 10 kotak di atas untuk memunculkan tombol Submit...");
        fillHintLbl.setFont(new Font("Arial", Font.ITALIC, 14));
        fillHintLbl.setForeground(dungeonGoldText);

        bottomSubmitBar.add(fillHintLbl);
        bottomSubmitBar.add(submitBtn);
        panel.add(bottomSubmitBar, BorderLayout.SOUTH);

        // Pantau apakah semua 6 kotak sudah terisi agar tulisan Submit muncul
        Runnable checkAllFilled = () -> {
            boolean allFilled = true;
            for (int i = 0; i < totalTerms; i++) {
                if (answerBoxes[i].getText().trim().isEmpty()) {
                    allFilled = false;
                    break;
                }
            }
            submitBtn.setVisible(allFilled);
            fillHintLbl.setVisible(!allFilled);
            bottomSubmitBar.revalidate();
            bottomSubmitBar.repaint();
        };

        for (int i = 0; i < totalTerms; i++) {
            final int boxIndex = i;
            answerBoxes[i].getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) { checkAllFilled.run(); }
                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) { checkAllFilled.run(); }
                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) { checkAllFilled.run(); }
            });
            answerBoxes[i].addActionListener(e -> {
                if (boxIndex < totalTerms - 1) {
                    answerBoxes[boxIndex + 1].requestFocusInWindow();
                } else if (submitBtn.isVisible()) {
                    submitBtn.doClick();
                }
            });
        }

        // Validasi ketika tombol Submit ditekan (Hijau = Benar, Merah = Salah -> -1 Live per submit)
        submitBtn.addActionListener(e -> {
            boolean anyWrong = false;
            int correctBoxesCount = 0;

            for (int i = 0; i < totalTerms; i++) {
                String raw = answerBoxes[i].getText().trim();
                boolean isBoxCorrect = false;
                try {
                    int val = Integer.parseInt(raw);
                    if (val == sequenceValues[i]) {
                        isBoxCorrect = true;
                    }
                } catch (NumberFormatException ignored) {
                    isBoxCorrect = false;
                }

                if (isBoxCorrect) {
                    correctBoxesCount++;
                    answerBoxes[i].setBackground(new Color(22, 101, 52));
                    answerBoxes[i].setBorder(BorderFactory.createLineBorder(new Color(74, 222, 128), 3));
                    answerBoxes[i].setEditable(false);
                    noteLabels[i].setText("✓ = " + sequenceValues[i]);
                    noteLabels[i].setForeground(new Color(134, 239, 172));
                } else {
                    anyWrong = true;
                    answerBoxes[i].setBackground(new Color(127, 29, 29));
                    answerBoxes[i].setBorder(BorderFactory.createLineBorder(new Color(248, 113, 113), 3));
                    noteLabels[i].setText("✗ Salah");
                    noteLabels[i].setForeground(new Color(252, 165, 165));
                }
            }

            if (!anyWrong) {
                String jenisBarisan = isGeometricFinal ? "Barisan Geometri" : "Barisan Aritmatika";
                StringBuilder seqStr = new StringBuilder();
                for (int i = 0; i < totalTerms; i++) {
                    if (i > 0) seqStr.append(", ");
                    seqStr.append(sequenceValues[i]);
                }
                summaryNotesLbl.setText("Notes Hasil (" + jenisBarisan + "): " + seqStr.toString());
                summaryNotesLbl.setForeground(new Color(134, 239, 172));

                JOptionPane.showMessageDialog(
                    panel,
                    "Sempurna! Semua 10 kotak benar (" + jenisBarisan + "):\n" + seqStr.toString(),
                    "Quest Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
                );
                finishMinigame(true, "Deret Aritmatika/Geometri berhasil diselesaikan!");
            } else {
                // Setiap kali submit dan masih ada kotak merah -> Lives -1
                lives[0]--;
                summaryNotesLbl.setText("Notes Hasil: " + correctBoxesCount + "/10 kotak benar. Perbaiki kotak merah lalu Submit lagi!");
                summaryNotesLbl.setForeground(new Color(252, 165, 165));

                if (lives[0] <= 0) {
                    livesLbl.setText("LIVES: HABIS (0/3)");
                    StringBuilder ansStr = new StringBuilder();
                    for (int i = 0; i < totalTerms; i++) {
                        if (i > 0) ansStr.append(", ");
                        ansStr.append(sequenceValues[i]);
                    }
                    handleChallengeFailure(panel, 3, "Nyawa habis (0/3)! Jawaban yang benar: " + ansStr.toString());
                } else {
                    String hearts = "";
                    for (int l = 0; l < lives[0]; l++) hearts += "♥ ";
                    livesLbl.setText("LIVES: " + hearts.trim() + " (" + lives[0] + "/3)");
                    JOptionPane.showMessageDialog(
                        panel,
                        "Masih ada kotak berwarna merah! Nyawa berkurang 1 (Sisa nyawa: " + lives[0] + "/3).",
                        "Periksa Kembali",
                        JOptionPane.WARNING_MESSAGE
                    );
                }
            }
        });

        panel.revalidate();
        panel.repaint();
    }

    static void challenge4() {
        activeChallengeNum = 3;
        if (frame != null) {
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
        playSequenceBoxPuzzle(challengePanels[3]);
        sceneAction.accept("Challenge4");
    }

    static void challenge5() {
        activeChallengeNum = 4;
        if (frame != null) {
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
        playLockCombinationPuzzle(challengePanels[4]);
        sceneAction.accept("Challenge5");
    }

    static void callMiniGame(int index) {
        switch (index) {
            case 0: minigame1(); break;
            case 1: minigame2(); break;
            case 2: minigame3(); break;
            case 3: minigame4(); break;
            case 4: minigame5(); break;
            case 5: minigame6(); break;
            case 6: minigame7(); break;
            case 7: minigame8(); break;
        }
    }

    static void callChallenge(int index) {
        switch (index) {
            case 0: challenge1(); break;
            case 1: challenge2(); break;
            case 2: challenge3(); break;
            case 3: challenge4(); break;
            case 4: challenge5(); break;
        }
    }

    static int countTrue(boolean[] values) {
        int count = 0;
        for (boolean value : values) {
            if (value) count++;
        }
        return count;
    }

    // ==========================================
    // PITY SYSTEM UNTUK KUNCI
    // ==========================================
    static boolean giveKey(boolean[] keyInventory, int openedChests, int totalChests) {
        int currentKeys = countTrue(keyInventory);
        if (currentKeys >= 3) {
            return false;
        }

        int remaining = totalChests - openedChests;
        int needed = 3 - currentKeys;

        int chance;
        if (remaining <= needed) {
            chance = 100;
        } else {
            chance = Math.min(85, 20 + pityCounter * 15);
        }

        int roll = (int) (Math.random() * 100);

        if (roll < chance) {
            for (int i = 0; i < keyInventory.length; i++) {
                if (!keyInventory[i]) {
                    keyInventory[i] = true;
                    break;
                }
            }
            pityCounter = 0;
            return true;
        } else {
            pityCounter++;
            return false;
        }
    }

    static int[][] copyMap(int[][] source) {
        int[][] copy = new int[source.length][source[0].length];

        for (int row = 0; row < source.length; row++) {
            System.arraycopy(source[row], 0, copy[row], 0, source[row].length);
        }

        return copy;
    }


    // ==== SAVE / LOAD SYSTEM (10 SLOT) ====
    static final String SAVE_FILE_PATH = "src/data.txt";
    static final int TOTAL_SAVE_SLOTS = 10;

    static String[] readSaveSlots() {
        String[] slots = new String[TOTAL_SAVE_SLOTS];
        java.util.Arrays.fill(slots, "");
        try {
            java.io.File file = new java.io.File(SAVE_FILE_PATH);
            if (!file.exists()) {
                file.getParentFile().mkdirs();
                try (java.io.PrintWriter writer = new java.io.PrintWriter(file)) {
                    for (int i = 0; i < TOTAL_SAVE_SLOTS; i++) writer.println();
                }
            }
            java.util.List<String> savedLines = java.nio.file.Files.readAllLines(
                file.toPath(), java.nio.charset.StandardCharsets.UTF_8
            );
            for (int i = 0; i < TOTAL_SAVE_SLOTS && i < savedLines.size(); i++) {
                slots[i] = savedLines.get(i).trim();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                frame, "Gagal membaca data.txt:\n" + ex.getMessage(),
                "Load Error", JOptionPane.ERROR_MESSAGE
            );
        }
        return slots;
    }

    static void writeSaveSlot(int slot, String rawData) throws IOException {
        if (slot < 1 || slot > TOTAL_SAVE_SLOTS) {
            throw new IllegalArgumentException("Slot tidak valid.");
        }
        String[] slots = readSaveSlots();
        slots[slot - 1] = rawData;
        try (java.io.PrintWriter writer = new java.io.PrintWriter(
                new java.io.OutputStreamWriter(
                    new java.io.FileOutputStream(SAVE_FILE_PATH),
                    java.nio.charset.StandardCharsets.UTF_8))) {
            for (int i = 0; i < TOTAL_SAVE_SLOTS; i++) {
                writer.println(slots[i] == null ? "" : slots[i]);
            }
        }
    }

    static String formatSaveData(
        String difficulty, int[][] map, int[] playerPosition,
        boolean[] keys, boolean[] crystals, int[][] crystalPositions,
        int[] challengeTypes, int openedChests, boolean bossTriggered,
        int savedPity, int completedChallenges, int savedAmbush,
        int hp, int mana, String[][] items
    ) {
        StringBuilder data = new StringBuilder();
        data.append(difficulty).append('\n');
        data.append(playerPosition[0]).append('\n');
        data.append(playerPosition[1]).append('\n');

        for (int r = 0; r < map.length; r++) {
            for (int c = 0; c < map[r].length; c++) {
                if (c > 0) data.append(',');
                data.append(map[r][c]);
            }
            data.append('\n');
        }

        for (boolean key : keys) data.append(key ? '1' : '0');
        data.append('\n');
        for (boolean crystal : crystals) data.append(crystal ? '1' : '0');
        data.append('\n');

        for (int i = 0; i < crystalPositions.length; i++) {
            data.append(crystalPositions[i][0]).append(',')
                .append(crystalPositions[i][1]).append('\n');
        }

        for (int i = 0; i < challengeTypes.length; i++) {
            if (i > 0) data.append(',');
            data.append(challengeTypes[i]);
        }
        data.append('\n');

        data.append(openedChests).append('\n');
        data.append(bossTriggered).append('\n');
        data.append(savedPity).append('\n');
        data.append(completedChallenges).append('\n');
        data.append(savedAmbush).append('\n');
        data.append(hp).append('\n');
        data.append(mana).append('\n');

        for (int i = 0; i < items.length; i++) {
            String name = items[i][0] == null ? "" : items[i][0];
            String count = items[i][1] == null ? "0" : items[i][1];
            data.append(name.replace("\\", "\\\\").replace("|", "\\|"))
                .append('|').append(count).append('\n');
        }

        // Data disimpan sebagai teks biasa (raw), bukan Base64.
        // Tanda titik koma menggantikan newline agar satu slot tetap satu baris
        // di dalam data.txt.
        return data.toString().replace("\n", ";");
    }

    static String parseSaveData(String rawData) {
        // Mengembalikan pemisah titik koma menjadi newline agar format
        // pembacaan Load tetap sederhana.
        return rawData.replace(";", "\n");
    }

    public static void main(String[] args) {
        playerItems[0][0] = "Healing Potion";
        playerItems[0][1] = "2";
        playMusic();

        frame = new JFrame("Math Dungeon");
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        CardLayout cardLayout = new CardLayout();
        JPanel mainPanel = new JPanel(cardLayout);


        Font gameFontTitle;
        try {
            gameFontTitle = Font.createFont(
                Font.TRUETYPE_FONT,
                new File("src/font/Orbitron.ttf")
            ).deriveFont(Font.BOLD, 80f);
        } catch (FontFormatException | IOException e) {
            gameFontTitle = new Font("Monospaced", Font.BOLD, 80);
        }

        Font gameFontButton;
        try {
            gameFontButton = Font.createFont(
                Font.TRUETYPE_FONT,
                new File("src/font/Orbitron.ttf")
            ).deriveFont(Font.BOLD, 22f);
        } catch (FontFormatException | IOException e) {
            gameFontButton = new Font("Monospaced", Font.BOLD, 22);
        }

        Font gameFontSubTitle;
        try {
            gameFontSubTitle = Font.createFont(
                Font.TRUETYPE_FONT,
                new File("src/font/Orbitron.ttf")
            ).deriveFont(Font.BOLD, 30f);
        } catch (FontFormatException | IOException e) {
            gameFontSubTitle = new Font("Monospaced", Font.BOLD, 30);
        }

        JPanel homePanel = new JPanel(new GridBagLayout()) {
            BufferedImage background;

            {
                try {
                    background = ImageIO.read(
                        new File("src/element/background.jpeg")
                    );
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (background != null) {
                    g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel titleLabel = new JLabel("Math Dungeon");
        titleLabel.setFont(gameFontTitle);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setOpaque(false);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;

        homePanel.add(titleLabel, gbc);

        JButton startBtn = new JButton("Start");
        startBtn.setFont(gameFontButton);
        startBtn.setPreferredSize(new Dimension(420, 50));

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;

        homePanel.add(startBtn, gbc);

        JButton loadBtn = new JButton("Load");
        loadBtn.setFont(gameFontButton);
        loadBtn.setPreferredSize(new Dimension(420, 50));

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;

        homePanel.add(loadBtn, gbc);

        JPanel bottomButtons = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 20, 0)
        );

        bottomButtons.setOpaque(false);

        JButton howToPlay = new JButton("How to Play");
        howToPlay.setFont(gameFontButton);
        howToPlay.setPreferredSize(new Dimension(200, 50));

        JButton closeBtn = new JButton("Exit");
        closeBtn.setFont(gameFontButton);
        closeBtn.setPreferredSize(new Dimension(200, 50));

        bottomButtons.add(howToPlay);
        bottomButtons.add(closeBtn);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;

        homePanel.add(bottomButtons, gbc);

        JPanel diffPanel = new JPanel(new GridBagLayout()) {
            BufferedImage background;

            {
                try {
                    background = ImageIO.read(
                        new File("src/element/background2.jpeg")
                    );
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (background != null) {
                    g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };

        GridBagConstraints gbcDiff = new GridBagConstraints();
        gbcDiff.insets = new Insets(15, 15, 15, 15);
        gbcDiff.gridx = 0;
        gbcDiff.gridy = 0;

        JLabel diffLabel = new JLabel("Pilih Tingkat Kesulitan");
        diffLabel.setFont(gameFontSubTitle);
        diffLabel.setForeground(Color.WHITE);
        diffPanel.add(diffLabel, gbcDiff);

        JButton sdBtn = new JButton("SD");
        sdBtn.setFont(gameFontButton);
        sdBtn.setPreferredSize(new Dimension(200, 50));
        gbcDiff.gridy = 1;
        diffPanel.add(sdBtn, gbcDiff);

        JButton smpBtn = new JButton("SMP");
        smpBtn.setFont(gameFontButton);
        smpBtn.setPreferredSize(new Dimension(200, 50));
        gbcDiff.gridy = 2;
        diffPanel.add(smpBtn, gbcDiff);

        JButton smaBtn = new JButton("SMA");
        smaBtn.setFont(gameFontButton);
        smaBtn.setPreferredSize(new Dimension(200, 50));
        gbcDiff.gridy = 3;
        diffPanel.add(smaBtn, gbcDiff);

        mainPanel.add(homePanel, "HomeMenu");
        mainPanel.add(diffPanel, "DifficultyMenu");

        // Kartu cerita sebelum pemain memasuki map.
        JPanel introPanel = new JPanel(new BorderLayout(20, 20)) {
            BufferedImage background;
            {
                try { background = ImageIO.read(new File("src/element/background2.jpeg")); }
                catch (IOException ex) { background = null; }
            }
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (background != null) g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
                else { g.setColor(new Color(12, 12, 24)); g.fillRect(0, 0, getWidth(), getHeight()); }
            }
        };
        introPanel.setBorder(BorderFactory.createEmptyBorder(35, 55, 25, 55));

        JLabel introStoryLabel = new JLabel("", SwingConstants.CENTER);
        introStoryLabel.setForeground(Color.WHITE);
        introStoryLabel.setFont(new Font("Monospaced", Font.BOLD, 30));

        JLabel introTitleLabel = new JLabel("", SwingConstants.CENTER);
        introTitleLabel.setForeground(new Color(255, 220, 120));
        introTitleLabel.setFont(gameFontSubTitle.deriveFont(Font.BOLD, 38f));

        JPanel introCenter = new JPanel(new GridLayout(2, 1, 10, 25));
        introCenter.setOpaque(false);

        introCenter.setBorder(
            BorderFactory.createEmptyBorder(150, 0, 0, 0)
        );

        introCenter.add(introStoryLabel);
        introCenter.add(introTitleLabel);
        introPanel.add(introCenter, BorderLayout.CENTER);

        JButton introNextButton = new JButton("Next");
        introNextButton.setFont(gameFontButton);
        introNextButton.setPreferredSize(new Dimension(220, 48));
        JPanel introBottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        introBottom.setOpaque(false);
        introBottom.add(introNextButton);
        introPanel.add(introBottom, BorderLayout.SOUTH);
        mainPanel.add(introPanel, "IntroScene");

        // Kartu Game Over untuk kondisi HP pemain habis.
        JPanel gameOverPanel = new JPanel(new GridBagLayout()) {
            BufferedImage background;
            {
                try { background = ImageIO.read(new File("src/element/Lose.png")); }
                catch (IOException ex) { background = null; }
            }
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (background != null) g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
                else { g.setColor(Color.BLACK); g.fillRect(0, 0, getWidth(), getHeight()); }
            }
        };
        JLabel gameOverLabel = new JLabel("GAME OVER");
        gameOverLabel.setForeground(Color.WHITE);
        gameOverLabel.setFont(gameFontTitle.deriveFont(Font.BOLD, 64f));
        JButton gameOverHomeButton = new JButton("Back to Menu");
        gameOverHomeButton.setFont(gameFontButton.deriveFont(18f));
        JPanel gameOverContent = new JPanel();
        gameOverContent.setOpaque(false);
        gameOverContent.setLayout(new BoxLayout(gameOverContent, BoxLayout.Y_AXIS));
        gameOverLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        gameOverHomeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        gameOverContent.add(gameOverLabel);
        gameOverContent.add(Box.createVerticalStrut(25));
        gameOverContent.add(gameOverHomeButton);
        gameOverPanel.add(gameOverContent);
        mainPanel.add(gameOverPanel, "GameOverScene");
        gameOverHomeButton.addActionListener(e -> {
            stopFightMusic();
            stopEndingMusic();
            stopExplorationMusic();
            stopMusic();
            playerHP = PLAYER_MAX_HP;
            playerMana = PLAYER_MAX_MANA;
            playMusic();
            cardLayout.show(mainPanel, "HomeMenu");
        });
        gameOverAction = () -> {
            stopFightMusic();
            stopExplorationMusic();
            stopMusic();
            cardLayout.show(mainPanel, "GameOverScene");
        };

        final int[][] map;
        final BufferedImage tileset;
        final BufferedImage characterSheet;
        final BufferedImage[][] playerSprites = new BufferedImage[4][3];
        final BufferedImage[] crystalFrames = new BufferedImage[2];
        final BufferedImage[] chestFrames = new BufferedImage[2];
        final int firstGid;
        final int mapTileWidth = 16;
        final int mapTileHeight = 16;

        
        try {
            map = loadTiledMap("src/element/Map.tmj");
            tileset = ImageIO.read(
                new File("src/element/dungeon_tiles.png")
            );
            characterSheet = ImageIO.read(
                new File("src/element/Character_TileSet.png")
            );

            if (characterSheet == null) {
                throw new IOException("Explor.png tidak dapat dibaca.");
            }

            for (int i = 0; i < 3; i++) {
                int spriteCol = 9 + i;
                playerSprites[0][i] = extractCharacterFrame(characterSheet, spriteCol, 4);
                playerSprites[2][i] = extractCharacterFrame(characterSheet, spriteCol, 5);
                playerSprites[3][i] = extractCharacterFrame(characterSheet, spriteCol, 6);
                playerSprites[1][i] = extractCharacterFrame(characterSheet, spriteCol, 7);
            }

            crystalFrames[0] = ImageIO.read(
                new File("src/element/crystal1.png")
            );
            crystalFrames[1] = ImageIO.read(
                new File("src/element/crystal2.png")
            );

            chestFrames[0] = ImageIO.read(
                new File("src/element/chest1.png")
            );
            chestFrames[1] = ImageIO.read(
                new File("src/element/chest2.png")
            );
            firstGid = getFirstGid("src/element/Map.tmj");

            if (tileset == null) {
                throw new IOException("dungeon_tiles.png tidak dapat dibaca.");
            }

            for (int i = 0; i < 2; i++) {
                if (crystalFrames[i] == null) {
                    throw new IOException(
                        "File crystal frame ke-" + (i + 1) + " tidak dapat dibaca."
                    );
                }
                if (chestFrames[i] == null) {
                    throw new IOException(
                        "File chest frame ke-" + (i + 1) + " tidak dapat dibaca."
                    );
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                frame,
                "Gagal memuat map atau tileset:\n" + e.getMessage(),
                "Map Loading Error",
                JOptionPane.ERROR_MESSAGE
            );
            e.printStackTrace();
            return;
        }

        randomizeCrystalLocations(map, 3);

        final int tilesetColumns = tileset.getWidth() / mapTileWidth;

        final int[] playerPos = findSpawn(map);

        final boolean[] keyInventory = new boolean[3];
        final boolean[] crystalInventory = new boolean[3];
        

        // Acak urutan 4 challenge yang tersedia (0=Challenge1, 1=Challenge2, 2=Challenge3, 3=Challenge4)
        // Acak urutan 5 challenge yang tersedia (0=Challenge1 .. 4=Challenge5)
        // Lalu ambil 3 pertama untuk 3 kristal sehingga setiap kristal mendapat challenge unik tanpa duplikat
        final int[] availableChallenges = {0, 1, 2, 3, 4};
        for (int i = availableChallenges.length - 1; i > 0; i--) {
            int j = randomNumber(0, i);
            int tmp = availableChallenges[i];
            availableChallenges[i] = availableChallenges[j];
            availableChallenges[j] = tmp;
        }

        final int[][] crystalLocations = new int[3][2];
        final int[] crystalChallengeType = new int[3];
        int foundCrystalCount = 0;

        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[0].length; col++) {
                if (map[row][col] == 163 && foundCrystalCount < 3) {
                    crystalLocations[foundCrystalCount][0] = row;
                    crystalLocations[foundCrystalCount][1] = col;
                    // Tetapkan 1 jenis challenge tetap & unik untuk masing-masing kristal
                    crystalChallengeType[foundCrystalCount] = availableChallenges[foundCrystalCount];
                    foundCrystalCount++;
                }
            }
        }

        int chestTotal = 0;
        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[0].length; col++) {
                if (map[row][col] == 86) {
                    chestTotal++;
                }
            }
        }

        final int totalChestCount = chestTotal;
        final int[] openedChestCount = { 0 };
        final int[][][] savedMapState = { copyMap(map) };
        final int[] savedPlayerPosition = { playerPos[0], playerPos[1] };
        // Boss tile 59 di bagian atas map hanya memicu pertarungan satu kali.
        final boolean[] upperBossTriggered = {false};
        final int[] pendingCrystalIndex = { -1 };
        final boolean[] sceneWasChest = { false };

        final String[] miniGameNames = {
            "MiniGame1", "MiniGame2", "MiniGame3", "MiniGame4",
            "MiniGame5", "MiniGame6", "MiniGame7", "MiniGame8"
        };
        final int tileSize = 128;

        final BufferedImage[] crystalDisplayFrames = new BufferedImage[2];
        final BufferedImage[] chestDisplayFrames = new BufferedImage[2];

        for (int i = 0; i < 2; i++) {
            crystalDisplayFrames[i] = scaleImage(
                crystalFrames[i], tileSize, tileSize
            );
            chestDisplayFrames[i] = scaleImage(
                chestFrames[i], tileSize, tileSize
            );
        }

        // ==== LOAD KUNCI IMAGE ====
        BufferedImage tmpKeyImage = null;
        try {
            tmpKeyImage = ImageIO.read(new File("src/element/kunci.png"));
        } catch (Exception ex) {
            System.out.println("Kunci image not found: " + ex.getMessage());
        }
        final BufferedImage keyImage = tmpKeyImage;

        final int tilesetRows = tileset.getHeight() / mapTileHeight;
        final BufferedImage[] scaledTiles = new BufferedImage[
            tilesetColumns * tilesetRows
        ];

        for (int tileId = 0; tileId < scaledTiles.length; tileId++) {
            int sourceX = (tileId % tilesetColumns) * mapTileWidth;
            int sourceY = (tileId / tilesetColumns) * mapTileHeight;

            BufferedImage tileImage = new BufferedImage(
                tileSize, tileSize, BufferedImage.TYPE_INT_ARGB
            );
            Graphics2D tileGraphics = tileImage.createGraphics();
            tileGraphics.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
            );
            tileGraphics.drawImage(
                tileset,
                0, 0, tileSize, tileSize,
                sourceX, sourceY,
                sourceX + mapTileWidth,
                sourceY + mapTileHeight,
                null
            );
            tileGraphics.dispose();
            scaledTiles[tileId] = tileImage;
        }

        final double[] playerDrawPos = {
            playerPos[1] * tileSize,
            playerPos[0] * tileSize
        };

        final int[] heldDirection = { 0, 0 };
        final int[] playerDirection = { 0 };
        final int[] playerFrame = { 0 };
        final long playerFrameInterval = 110_000_000L;
        final long[] lastPlayerFrame = { 0L };
        final int[] targetPos = { playerPos[0], playerPos[1] };
        final boolean[] moving = { false };
        final boolean[] interacting = { false };
        final double moveSpeed = 4.0;

        JPanel gamePanel = new JPanel(new BorderLayout());
        gamePanel.setBackground(Color.BLACK);
        mainPanel.add(gamePanel, "GamePlay");
        
        JLabel levelLabel = new JLabel(
            "Math Dungeon - Level 1 | Gunakan WASD atau Arrow Keys",
            SwingConstants.CENTER
        );
        levelLabel.setFont(new Font("Arial", Font.BOLD, 16));
        levelLabel.setForeground(Color.WHITE);
        levelLabel.setBorder(
            BorderFactory.createEmptyBorder(15, 5, 15, 5)
        );

        JPanel gameTopPanel = new JPanel(new BorderLayout());
        gameTopPanel.setBackground(Color.BLACK);
        gameTopPanel.add(levelLabel, BorderLayout.CENTER);

        JButton saveBtn = new JButton("Save");
        saveBtn.setFont(new Font("Arial", Font.BOLD, 14));
        saveBtn.setFocusable(false);
        JPanel saveButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 8));
        saveButtonPanel.setBackground(Color.BLACK);
        saveButtonPanel.add(saveBtn);
        gameTopPanel.add(saveButtonPanel, BorderLayout.EAST);

        gamePanel.add(gameTopPanel, BorderLayout.NORTH);

        final int[] chestFrame = { 0 };
        final int[] crystalFrame = { 0 };
        final boolean[] animationStarted = { false };

        JPanel mapPanel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
                );

                g2.setColor(Color.BLACK);
                g2.fillRect(0, 0, getWidth(), getHeight());

                int mapWidth = map[0].length * tileSize;
                int mapHeight = map.length * tileSize;

                int cameraX = getWidth() / 2
                    - (int) (playerDrawPos[0] + tileSize / 2);

                int cameraY = getHeight() / 2
                    - (int) (playerDrawPos[1] + tileSize / 2);

                if (mapWidth > getWidth()) {
                    cameraX = Math.min(
                        0,
                        Math.max(getWidth() - mapWidth, cameraX)
                    );
                } else {
                    cameraX = (getWidth() - mapWidth) / 2;
                }

                if (mapHeight > getHeight()) {
                    cameraY = Math.min(
                        0,
                        Math.max(getHeight() - mapHeight, cameraY)
                    );
                } else {
                    cameraY = (getHeight() - mapHeight) / 2;
                }

                int firstCol = Math.max(0, -cameraX / tileSize);
                int lastCol = Math.min(
                    map[0].length - 1,
                    (getWidth() - cameraX) / tileSize + 1
                );

                int firstRow = Math.max(0, -cameraY / tileSize);
                int lastRow = Math.min(
                    map.length - 1,
                    (getHeight() - cameraY) / tileSize + 1
                );

                for (int row = firstRow; row <= lastRow; row++) {
                    for (int col = firstCol; col <= lastCol; col++) {

                        int gid = map[row][col];

                        if (gid == 0) {
                            continue;
                        }

                        int screenX = cameraX + col * tileSize;
                        int screenY = cameraY + row * tileSize;

                        if (gid == 163) {
                            g2.drawImage(
                                crystalDisplayFrames[crystalFrame[0]],
                                screenX,
                                screenY,
                                this
                            );
                        } else if (gid == 86) {
                            g2.drawImage(
                                chestDisplayFrames[chestFrame[0]],
                                screenX,
                                screenY,
                                this
                            );
                        } else {
                            int tileId = gid - firstGid;
                            if (tileId >= 0 && tileId < scaledTiles.length) {
                                g2.drawImage(
                                    scaledTiles[tileId],
                                    screenX,
                                    screenY,
                                    this
                                );
                            }
                        }

                        // Garis pemisah tipis agar susunan tile dungeon terlihat lebih rapi.
                        // g2.setColor(new Color(10, 8, 20, 28));
                        // g2.drawRect(screenX, screenY, tileSize - 1, tileSize - 1);
                    }
                }

                int playerScreenX = cameraX + (int) playerDrawPos[0];
                int playerScreenY = cameraY + (int) playerDrawPos[1];

                int frameLimit = 3;
                BufferedImage currentPlayerSprite =
                    playerSprites[playerDirection[0]][playerFrame[0] % frameLimit];

                g2.drawImage(
                    currentPlayerSprite,
                    playerScreenX, playerScreenY,
                    tileSize, tileSize, this
                );

                // ==== GAMBAR KUNCI DI KANAN ATAS ====
                if (keyImage != null) {
                    int keySize = 50;
                    int keyGap = 5;
                    int keyMargin = 20;
                    int keyTop = 20;

                    int keyCount = 0;
                    for (int i = 0; i < keyInventory.length; i++) {
                        if (keyInventory[i]) keyCount++;
                    }

                    if (keyCount > 0) {
                        int totalKeyWidth = keyCount * keySize
                            + (keyCount - 1) * keyGap;
                        int startKeyX = getWidth() - totalKeyWidth - keyMargin;
                        int drawIdx = 0;
                        for (int i = 0; i < keyInventory.length; i++) {
                            if (keyInventory[i]) {
                                g2.drawImage(
                                    keyImage,
                                    startKeyX + drawIdx * (keySize + keyGap),
                                    keyTop,
                                    keySize, keySize,
                                    this
                                );
                                drawIdx++;
                            }
                        }
                    }

                    // Teks "Kunci: X/3"
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Arial", Font.BOLD, 14));
                    String keyText = "Kunci: " + keyCount + "/3";
                    int textW = g2.getFontMetrics().stringWidth(keyText);
                    int textX = getWidth() - keyMargin - textW;
                    int textY = keyTop + keySize + 18;
                    g2.drawString(keyText, textX, textY);
                }

                g2.dispose();
            }
        };

        mapPanel.setBackground(Color.BLACK);
        mapPanel.setFocusable(true);
        gamePanel.add(mapPanel, BorderLayout.CENTER);

        InputMap inputMap = mapPanel.getInputMap(
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        ActionMap actionMap = mapPanel.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke("pressed UP"), "pressUp");
        inputMap.put(KeyStroke.getKeyStroke("pressed W"), "pressUp");
        inputMap.put(KeyStroke.getKeyStroke("released UP"), "releaseUp");
        inputMap.put(KeyStroke.getKeyStroke("released W"), "releaseUp");

        inputMap.put(KeyStroke.getKeyStroke("pressed DOWN"), "pressDown");
        inputMap.put(KeyStroke.getKeyStroke("pressed S"), "pressDown");
        inputMap.put(KeyStroke.getKeyStroke("released DOWN"), "releaseDown");
        inputMap.put(KeyStroke.getKeyStroke("released S"), "releaseDown");

        inputMap.put(KeyStroke.getKeyStroke("pressed LEFT"), "pressLeft");
        inputMap.put(KeyStroke.getKeyStroke("pressed A"), "pressLeft");
        inputMap.put(KeyStroke.getKeyStroke("released LEFT"), "releaseLeft");
        inputMap.put(KeyStroke.getKeyStroke("released A"), "releaseLeft");

        inputMap.put(KeyStroke.getKeyStroke("pressed RIGHT"), "pressRight");
        inputMap.put(KeyStroke.getKeyStroke("pressed D"), "pressRight");
        inputMap.put(KeyStroke.getKeyStroke("released RIGHT"), "releaseRight");
        inputMap.put(KeyStroke.getKeyStroke("released D"), "releaseRight");

        actionMap.put("pressUp", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ambushChange();
                heldDirection[0] = -1;
                heldDirection[1] = 0;
                playerDirection[0] = 1;
                playerFrame[0] = 0;
            }
        });

        actionMap.put("releaseUp", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (heldDirection[0] == -1 && heldDirection[1] == 0) {
                    heldDirection[0] = 0;
                    heldDirection[1] = 0;
                }
            }
        });

        actionMap.put("pressDown", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ambushChange();
                heldDirection[0] = 1;
                heldDirection[1] = 0;
                playerDirection[0] = 0;
                playerFrame[0] = 0;
            }
        });

        actionMap.put("releaseDown", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (heldDirection[0] == 1 && heldDirection[1] == 0) {
                    heldDirection[0] = 0;
                    heldDirection[1] = 0;
                }
            }
        });

        actionMap.put("pressLeft", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ambushChange();
                heldDirection[0] = 0;
                heldDirection[1] = -1;
                playerDirection[0] = 2;
                playerFrame[0] = 0;
            }
        });

        actionMap.put("releaseLeft", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (heldDirection[0] == 0 && heldDirection[1] == -1) {
                    heldDirection[0] = 0;
                    heldDirection[1] = 0;
                }
            }
        });

        actionMap.put("pressRight", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ambushChange();
                heldDirection[0] = 0;
                heldDirection[1] = 1;
                playerDirection[0] = 3;
                playerFrame[0] = 0;
            }
        });

        actionMap.put("releaseRight", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (heldDirection[0] == 0 && heldDirection[1] == 1) {
                    heldDirection[0] = 0;
                    heldDirection[1] = 0;
                }
            }
        });

        final long animationInterval = 500_000_000L;
        final long[] lastUpdate = { 0L };
        final long[] lastObjectAnimation = { 0L };

        Timer gameLoopTimer = new Timer(16, e -> {
            long now = System.nanoTime();

            if (isPaused) {
                lastUpdate[0] = now;
                lastPlayerFrame[0] = now;
                lastObjectAnimation[0] = now;
                return;
            }
            if (lastUpdate[0] == 0L) {
                lastUpdate[0] = now;
            }

            double deltaTime = (now - lastUpdate[0]) / 1_000_000_000.0;
            lastUpdate[0] = now;

            deltaTime = Math.min(deltaTime, 0.05);

            boolean needsRepaint = false;

            if (lastObjectAnimation[0] == 0L) {
                lastObjectAnimation[0] = now;
            }

            long animationElapsed = now - lastObjectAnimation[0];
            if (animationElapsed >= animationInterval) {
                int frameSteps = (int) (animationElapsed / animationInterval);
                chestFrame[0] = (chestFrame[0] + frameSteps) % 2;
                crystalFrame[0] = (crystalFrame[0] + frameSteps) % 2;
                lastObjectAnimation[0] += frameSteps * animationInterval;
                needsRepaint = true;
            }

            if (moving[0]) {
                if (lastPlayerFrame[0] == 0L) {
                    lastPlayerFrame[0] = now;
                }
                if (now - lastPlayerFrame[0] >= playerFrameInterval) {
                    int frameLimit = 3;
                    playerFrame[0] = (playerFrame[0] + 1) % frameLimit;
                    lastPlayerFrame[0] = now;
                    needsRepaint = true;
                }
            } else {
                playerFrame[0] = 0;
                lastPlayerFrame[0] = now;
            }

            if (!moving[0] &&
                    (heldDirection[0] != 0 || heldDirection[1] != 0)) {

                int nextRow = playerPos[0] + heldDirection[0];
                int nextCol = playerPos[1] + heldDirection[1];

                if (nextRow >= 0 && nextRow < map.length &&
                        nextCol >= 0 && nextCol < map[0].length &&
                        isWalkable(map[nextRow][nextCol])) {

                    targetPos[0] = nextRow;
                    targetPos[1] = nextCol;
                    moving[0] = true;
                }
            }

            if (moving[0]) {
                double targetX = targetPos[1] * tileSize;
                double targetY = targetPos[0] * tileSize;
                double distance = moveSpeed * tileSize * deltaTime;

                double dx = targetX - playerDrawPos[0];
                double dy = targetY - playerDrawPos[1];

                if (Math.abs(dx) <= distance &&
                        Math.abs(dy) <= distance) {

                    playerDrawPos[0] = targetX;
                    playerDrawPos[1] = targetY;

                    playerPos[0] = targetPos[0];
                    playerPos[1] = targetPos[1];

                    moving[0] = false;

                    // Tile 59 yang berada di area atas map akan memulai Boss Fight.
                    if (!upperBossTriggered[0] && map[playerPos[0]][playerPos[1]] == 59 && playerPos[0] < map.length / 2) {
                        if(challengeComplete<3){
                            JOptionPane.showMessageDialog(
                                frame,
                                "Kamu belum mendapatkan crystal",
                                "Boss Level",
                                JOptionPane.INFORMATION_MESSAGE
                            );
                        }else{
                            upperBossTriggered[0] = true;
                            heldDirection[0] = 0;
                            heldDirection[1] = 0;
                            fight(1);
                            return;
                        }
                        
                    }

                } else {
                    if (dx != 0) {
                        playerDrawPos[0] += Math.signum(dx) * distance;
                    }
                    if (dy != 0) {
                        playerDrawPos[1] += Math.signum(dy) * distance;
                    }
                }

                needsRepaint = true;
            }

            if (needsRepaint) {
                mapPanel.repaint();
            }
        });
        gameLoopTimer.setCoalesce(true);

        inputMap.put(KeyStroke.getKeyStroke("ENTER"), "interact");
        actionMap.put("interact", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {

                if (moving[0] || interacting[0]) {
                    return;
                }
                interacting[0] = true;

                int row = playerPos[0];
                int col = playerPos[1];
                int currentTile = map[row][col];

                if (currentTile == 86) {
                    savedMapState[0] = copyMap(map);
                    savedPlayerPosition[0] = row;
                    savedPlayerPosition[1] = col;
                    sceneWasChest[0] = true;
                    pendingCrystalIndex[0] = -1;

                    heldDirection[0] = 0;
                    heldDirection[1] = 0;
                    gameLoopTimer.stop();

                    int randomMiniGame = randomNumber(0, miniGameNames.length - 1);
                    interacting[0] = false;
                    callMiniGame(randomMiniGame);
                    return;
                }

                // Cek apakah pemain berdiri tepat di atas kristal (gid 163)
                int crystalIndex = -1;
                for (int i = 0; i < crystalLocations.length; i++) {
                    if (crystalLocations[i][0] == row && crystalLocations[i][1] == col) {
                        crystalIndex = i;
                        break;
                    }
                }

                if (currentTile == 163 && crystalIndex != -1) {
                    if (countTrue(keyInventory) <= 0) {
                        JOptionPane.showMessageDialog(
                            frame,
                            "Kamu membutuhkan Key untuk membuka Crystal!",
                            "Locked Crystal",
                            JOptionPane.WARNING_MESSAGE
                        );
                        interacting[0] = false;
                        return;
                    }
                    savedMapState[0] = copyMap(map);
                    savedPlayerPosition[0] = row;
                    savedPlayerPosition[1] = col;
                    sceneWasChest[0] = false;
                    pendingCrystalIndex[0] = crystalIndex;

                    heldDirection[0] = 0;
                    heldDirection[1] = 0;
                    gameLoopTimer.stop();

                    // Jalankan model challenge yang tetap untuk kristal ini (soal di-generate baru setiap masuk)
                    int selectedChallenge = crystalChallengeType[crystalIndex];
                    if (selectedChallenge >= 0 && selectedChallenge < 5) {
                        callChallenge(selectedChallenge);
                    }
                }
                interacting[0] = false;
            }
        });

        for (int i = 0; i < miniGamePanels.length; i++) {
            JPanel scenePanel = new JPanel(new BorderLayout());
            scenePanel.setBackground(new Color(25, 25, 35));
            miniGamePanels[i] = scenePanel;
            mainPanel.add(scenePanel, miniGameNames[i]);
        }

        for (int i = 0; i < challengePanels.length; i++) {
            JPanel scenePanel = new JPanel(new BorderLayout());
            scenePanel.setBackground(new Color(25, 25, 35));
            challengePanels[i] = scenePanel;
            mainPanel.add(scenePanel, "Challenge" + (i + 1));
        }

        fightPanel = new JPanel();
        fightPanel.setBackground(Color.BLACK);
        mainPanel.add(fightPanel, "FightScene");

        // Panel ending Boss: background berubah sesuai hasil pertarungan.
        final BufferedImage[] endingBackground = {null};
        JPanel endingPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (endingBackground[0] != null) {
                    g.drawImage(endingBackground[0], 0, 0,
                        getWidth(), getHeight(), this);
                }
            }
        };

        JPanel endingTopPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        endingTopPanel.setOpaque(false);
        JButton endingHomeButton = new JButton("Home");
        endingHomeButton.setFont(gameFontButton);
        endingTopPanel.add(endingHomeButton);
        endingPanel.add(endingTopPanel, BorderLayout.NORTH);
        mainPanel.add(endingPanel, "EndingScene");

        endingHomeButton.addActionListener(e -> {
            stopEndingMusic();
            stopExplorationMusic();
            stopMusic();
            playMusic();
            cardLayout.show(mainPanel, "HomeMenu");
        });

        bossEndingAction = (won) -> {
            stopFightMusic();
            stopExplorationMusic();
            stopMusic();

            String imagePath = won
                ? "src/element/Win.png"
                : "src/element/Lose.png";
            endingBackground[0] = loadFightImage(imagePath);
            if (endingBackground[0] == null) {
                endingBackground[0] = null;
                endingPanel.setBackground(Color.BLACK);
            }

            endingPanel.revalidate();
            endingPanel.repaint();
            playEndingMusic();
            cardLayout.show(mainPanel, "EndingScene");
        };
        
        fightAction = (enemyType) -> {
            savedPlayerPosition[0] = playerPos[0];
            savedPlayerPosition[1] = playerPos[1];
            savedMapState[0] = copyMap(map);
            sceneWasChest[0] = false;
            pendingCrystalIndex[0] = -1;

            heldDirection[0] = 0;
            heldDirection[1] = 0;
            gameLoopTimer.stop();

            cardLayout.show(mainPanel, "FightScene");
        };

        sceneAction = (sceneName) -> {
            cardLayout.show(mainPanel, sceneName);
        };

        backToDungeonAction = () -> {
            // 1) Restore map & posisi player
            int[][] restoredMap = copyMap(savedMapState[0]);
            for (int row = 0; row < map.length; row++) {
                System.arraycopy(
                    restoredMap[row], 0, map[row], 0, restoredMap[row].length
                );
            }

            playerPos[0] = savedPlayerPosition[0];
            playerPos[1] = savedPlayerPosition[1];
            targetPos[0] = playerPos[0];
            targetPos[1] = playerPos[1];
            playerDrawPos[0] = playerPos[1] * tileSize;
            playerDrawPos[1] = playerPos[0] * tileSize;
            moving[0] = false;
            heldDirection[0] = 0;
            heldDirection[1] = 0;

            // 2) Apply hasil minigame
            if (sceneWasChest[0]) {
                if (lastMinigameSuccess) {
                    map[savedPlayerPosition[0]][savedPlayerPosition[1]] = 97;
                    openedChestCount[0]++;
                    boolean gotKey = giveKey(
                        keyInventory, openedChestCount[0], totalChestCount
                    );

                    String msg = "Minigame diselesaikan";
                    if (gotKey) {
                        msg += "\n+1 Kunci didapat! (Total: "
                            + countTrue(keyInventory) + "/3)";
                    } else {
                        msg += "\nBelum mendapat kunci.";
                    }
                    JOptionPane.showMessageDialog(
                        frame, msg, "Sukses",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                } else {
                    String msg = "Minigame gagal diselesaikan";
                    if (minigameResultMessage != null) {
                        msg += "\n" + minigameResultMessage;
                    }
                    JOptionPane.showMessageDialog(
                        frame, msg, "Gagal",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                }
            } else if (pendingCrystalIndex[0] >= 0) {
                if (lastMinigameSuccess) {
                    map[savedPlayerPosition[0]][savedPlayerPosition[1]] = 97;
                    for (int i = 0; i < keyInventory.length; i++) {
                        if (keyInventory[i]) {
                            keyInventory[i] = false;
                            break;
                        }
                    }
                    crystalInventory[pendingCrystalIndex[0]] = true;
                    challengeComplete++;
                    JOptionPane.showMessageDialog(
                        frame,
                        "Quest berhasil",
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                } else {
                    // Try Again Later: kembali ke map dan kristal tetap ada di posisinya dengan jenis challenge yang sama
                    String msg = "Quest ditunda / gagal diselesaikan.\nCrystal masih ada di tempatnya dan dapat dicoba kembali.";
                    if (minigameResultMessage != null) {
                        msg = minigameResultMessage + "\nCrystal masih ada di tempatnya dan dapat dicoba kembali.";
                    }
                    JOptionPane.showMessageDialog(
                        frame, msg, "Try Again Later",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                }
            }

            // 3) Reset flag
            pendingCrystalIndex[0] = -1;
            sceneWasChest[0] = false;
            lastMinigameSuccess = false;
            minigameResultMessage = null;

            // 4) Resume exploration music jika belum diputar
            if (explorationBgm == null) {
                playExplorationMusic();
            }

            // 5) Kembali ke gameplay
            cardLayout.show(mainPanel, "GamePlay");
            gameLoopTimer.start();
            mapPanel.requestFocusInWindow();
            mapPanel.repaint();
        };

        startBtn.addActionListener(e ->
            cardLayout.show(mainPanel, "DifficultyMenu")
        );

        saveBtn.addActionListener(e -> {
            if (moving[0] || interacting[0]
                    || heldDirection[0] != 0 || heldDirection[1] != 0) {
                JOptionPane.showMessageDialog(
                    frame,
                    "Tidak bisa save ketika pemain sedang bergerak atau berinteraksi.",
                    "Save ditolak",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            String[] slotOptions = new String[TOTAL_SAVE_SLOTS];
            for (int i = 0; i < TOTAL_SAVE_SLOTS; i++) {
                slotOptions[i] = "Slot " + (i + 1);
            }

            String selectedSlot = (String) JOptionPane.showInputDialog(
                frame,
                "Pilih slot untuk menyimpan permainan:",
                "Save Game",
                JOptionPane.QUESTION_MESSAGE,
                null,
                slotOptions,
                slotOptions[0]
            );

            if (selectedSlot == null) return;

            int slotNumber = Integer.parseInt(selectedSlot.replace("Slot ", ""));
            String saveData = formatSaveData(
                currentDifficulty[0], map, playerPos, keyInventory,
                crystalInventory, crystalLocations, crystalChallengeType,
                openedChestCount[0], upperBossTriggered[0], pityCounter,
                challengeComplete, ambushStep, playerHP, playerMana,
                playerItems
            );

            try {
                writeSaveSlot(slotNumber, saveData);
                JOptionPane.showMessageDialog(
                    frame, "Game berhasil disimpan ke Slot " + slotNumber + ".",
                    "Save Berhasil", JOptionPane.INFORMATION_MESSAGE
                );
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    frame, "Gagal menyimpan game:\n" + ex.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE
                );
            }
        });

        loadBtn.addActionListener(e -> {
            String[] slots = readSaveSlots();

            JDialog loadDialog = new JDialog(
                frame, "Load Game", true
            );
            loadDialog.setSize(460, 520);
            loadDialog.setResizable(false);
            loadDialog.setLocationRelativeTo(frame);

            JPanel slotListPanel = new JPanel();
            slotListPanel.setLayout(new BoxLayout(slotListPanel, BoxLayout.Y_AXIS));
            slotListPanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
            slotListPanel.setBackground(new Color(30, 30, 40));

            for (int i = 0; i < TOTAL_SAVE_SLOTS; i++) {
                final int slotNumber = i + 1;
                final String slotData = slots[i];

                String slotDescription = "Kosong";
                if (slotData != null && !slotData.trim().isEmpty()) {
                    try {
                        String[] fields = parseSaveData(slotData).split("\n", -1);
                        int savedRow = Integer.parseInt(fields[1]);
                        int savedCol = Integer.parseInt(fields[2]);
                        int keyCount = 0;
                        for (int k = 0; k < fields[3 + map.length].length(); k++) {
                            if (fields[3 + map.length].charAt(k) == '1') keyCount++;
                        }
                        slotDescription = "Level " + fields[0]
                            + " | Posisi: " + savedRow + ", " + savedCol
                            + " | Kunci: " + keyCount + "/3";
                    } catch (Exception ex) {
                        slotDescription = "Data rusak / tidak dapat dibaca";
                    }
                }

                JButton slotButton = new JButton(
                    "Slot " + slotNumber + "     -     " + slotDescription
                );
                slotButton.setAlignmentX(Component.CENTER_ALIGNMENT);
                slotButton.setMaximumSize(new Dimension(420, 38));
                slotButton.setHorizontalAlignment(SwingConstants.LEFT);
                slotButton.setEnabled(slotData != null && !slotData.trim().isEmpty());

                slotButton.addActionListener(ev -> {
                    try {
                        String[] fields = parseSaveData(slotData).split("\n", -1);
                        int index = 0;

                        String loadedDifficulty = fields[index++];
                        int loadedRow = Integer.parseInt(fields[index++]);
                        int loadedCol = Integer.parseInt(fields[index++]);

                        if (fields.length < 3 + map.length) {
                            throw new IOException("Struktur data save tidak sesuai.");
                        }

                        int[][] loadedMap = new int[map.length][map[0].length];
                        for (int r = 0; r < loadedMap.length; r++) {
                            String[] values = fields[index++].split(",");
                            if (values.length != loadedMap[r].length) {
                                throw new IOException("Ukuran map pada save tidak sesuai.");
                            }
                            for (int c = 0; c < loadedMap[r].length; c++) {
                                loadedMap[r][c] = Integer.parseInt(values[c]);
                            }
                        }

                        if (loadedRow < 0 || loadedRow >= map.length
                                || loadedCol < 0 || loadedCol >= map[0].length) {
                            throw new IOException("Posisi pemain pada save tidak valid.");
                        }

                        String loadedKeys = fields[index++];
                        for (int k = 0; k < keyInventory.length; k++) {
                            keyInventory[k] = k < loadedKeys.length()
                                && loadedKeys.charAt(k) == '1';
                        }

                        String loadedCrystals = fields[index++];
                        for (int k = 0; k < crystalInventory.length; k++) {
                            crystalInventory[k] = k < loadedCrystals.length()
                                && loadedCrystals.charAt(k) == '1';
                        }

                        for (int k = 0; k < crystalLocations.length; k++) {
                            String[] position = fields[index++].split(",");
                            crystalLocations[k][0] = Integer.parseInt(position[0]);
                            crystalLocations[k][1] = Integer.parseInt(position[1]);
                        }

                        String[] loadedChallenges = fields[index++].split(",");
                        for (int k = 0; k < crystalChallengeType.length; k++) {
                            crystalChallengeType[k] = Integer.parseInt(loadedChallenges[k]);
                        }

                        int loadedOpenedChests = Integer.parseInt(fields[index++]);
                        boolean loadedBossTriggered = Boolean.parseBoolean(fields[index++]);
                        int loadedPity = Integer.parseInt(fields[index++]);
                        int loadedChallengeComplete = Integer.parseInt(fields[index++]);
                        int loadedAmbush = Integer.parseInt(fields[index++]);
                        int loadedHP = Integer.parseInt(fields[index++]);
                        int loadedMana = Integer.parseInt(fields[index++]);

                        String[][] loadedItems = new String[playerItems.length][2];
                        for (int k = 0; k < loadedItems.length; k++) {
                            String itemLine = fields[index++];
                            int separator = itemLine.lastIndexOf('|');
                            loadedItems[k][0] = separator < 0 ? "" : itemLine.substring(0, separator);
                            loadedItems[k][1] = separator < 0 ? "0" : itemLine.substring(separator + 1);
                            loadedItems[k][0] = loadedItems[k][0].replace("\\|", "|").replace("\\\\", "\\");
                        }

                        for (int r = 0; r < map.length; r++) {
                            System.arraycopy(loadedMap[r], 0, map[r], 0, map[r].length);
                        }

                        currentDifficulty[0] = loadedDifficulty;
                        levelLabel.setText("Level - " + loadedDifficulty
                            + " | WASD / Arrow Keys | Enter to Interact");
                        playerPos[0] = loadedRow;
                        playerPos[1] = loadedCol;
                        targetPos[0] = loadedRow;
                        targetPos[1] = loadedCol;
                        playerDrawPos[0] = loadedCol * tileSize;
                        playerDrawPos[1] = loadedRow * tileSize;
                        moving[0] = false;
                        interacting[0] = false;
                        heldDirection[0] = 0;
                        heldDirection[1] = 0;

                        openedChestCount[0] = loadedOpenedChests;
                        upperBossTriggered[0] = loadedBossTriggered;
                        pityCounter = loadedPity;
                        challengeComplete = loadedChallengeComplete;
                        ambushStep = loadedAmbush;
                        playerHP = Math.max(0, Math.min(PLAYER_MAX_HP, loadedHP));
                        playerMana = Math.max(0, Math.min(PLAYER_MAX_MANA, loadedMana));
                        for (int k = 0; k < playerItems.length; k++) {
                            playerItems[k][0] = loadedItems[k][0];
                            playerItems[k][1] = loadedItems[k][1];
                        }

                        savedMapState[0] = copyMap(map);
                        savedPlayerPosition[0] = loadedRow;
                        savedPlayerPosition[1] = loadedCol;
                        sceneWasChest[0] = false;
                        pendingCrystalIndex[0] = -1;
                        lastMinigameSuccess = false;
                        minigameResultMessage = null;
                        animationStarted[0] = true;
                        long now = System.nanoTime();
                        lastUpdate[0] = now;
                        lastObjectAnimation[0] = now;
                        lastPlayerFrame[0] = now;

                        loadDialog.dispose();
                        stopMusic();
                        stopExplorationMusic();
                        playExplorationMusic();
                        cardLayout.show(mainPanel, "GamePlay");
                        gameLoopTimer.start();
                        mapPanel.requestFocusInWindow();
                        mapPanel.repaint();

                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(
                            loadDialog,
                            "Gagal memuat Slot " + slotNumber + ":\n" + ex.getMessage(),
                            "Load Error", JOptionPane.ERROR_MESSAGE
                        );
                    }
                });

                slotListPanel.add(slotButton);
                slotListPanel.add(Box.createVerticalStrut(8));
            }

            JScrollPane scrollPane = new JScrollPane(slotListPanel);
            scrollPane.setBorder(null);
            loadDialog.add(scrollPane, BorderLayout.CENTER);

            JButton closeLoadButton = new JButton("Close");
            closeLoadButton.addActionListener(ev -> loadDialog.dispose());
            JPanel closePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            closePanel.add(closeLoadButton);
            loadDialog.add(closePanel, BorderLayout.SOUTH);

            loadDialog.setVisible(true);
        });

        howToPlay.addActionListener(e ->
            JOptionPane.showMessageDialog(
                frame,
                "Semua orang pernah muda, tapi tidak semua orang pernah imo. Demn ga bro?\n~Hansen",
                "How to Play",
                JOptionPane.INFORMATION_MESSAGE
            )
        );

        closeBtn.addActionListener(e -> System.exit(0));

        final Timer[] introTypingTimer = {null};
        Runnable showIntro = () -> {
            if (introTypingTimer[0] != null) introTypingTimer[0].stop();
            introStoryLabel.setText("");
            introTitleLabel.setText("");
            cardLayout.show(mainPanel, "IntroScene");

            String story = "Konon, jauh di bawah reruntuhan kerajaan lama, terdapat sebuah dungeon "
                + "yang menyimpan harta dan kristal misterius. Banyak petualang mencoba masuk, "
                + "tetapi hanya mereka yang mampu memecahkan tantangan yang dapat mencapai ruang terakhir. "
                + "Selesaikan mini game untuk membuka Crystal Quest dan hadapi Boss di dalam dungeon.";
            String title = "KAMU MASUK KE MATH DUNGEON";
            final int[] storyIndex = {0};
            final int[] titleIndex = {0};
            introTypingTimer[0] = new Timer(28, null);
            introTypingTimer[0].addActionListener(ev -> {
                if (storyIndex[0] < story.length()) {
                    storyIndex[0]++;
                    introStoryLabel.setText("<html><div style='text-align:center;width:900px;'>"
                        + story.substring(0, storyIndex[0]) + "</div></html>");
                } else if (titleIndex[0] < title.length()) {
                    titleIndex[0]++;
                    introTitleLabel.setText(title.substring(0, titleIndex[0]));
                } else {
                    introTypingTimer[0].stop();
                }
            });
            introTypingTimer[0].start();
        };

        introNextButton.addActionListener(e -> {
            if (introTypingTimer[0] != null) introTypingTimer[0].stop();
            stopMusic();
            playExplorationMusic();
            cardLayout.show(mainPanel, "GamePlay");
            if (!animationStarted[0]) {
                long now = System.nanoTime();
                lastUpdate[0] = now;
                lastObjectAnimation[0] = now;
                lastPlayerFrame[0] = now;
                animationStarted[0] = true;
                gameLoopTimer.start();
            }
            SwingUtilities.invokeLater(() -> {
                mapPanel.revalidate();
                mapPanel.repaint();
                mapPanel.requestFocusInWindow();
            });
        });

        sdBtn.addActionListener(e -> {
            currentDifficulty[0] = "SD";
            levelLabel.setText("Level - SD | WASD / Arrow Keys | Enter to Interact");
            heldDirection[0] = 0;
            heldDirection[1] = 0;

            showIntro.run();
        });

        smpBtn.addActionListener(e -> {
            currentDifficulty[0] = "SMP";
            levelLabel.setText("Level - SMP | WASD / Arrow Keys | Enter to Interact");
            heldDirection[0] = 0;
            heldDirection[1] = 0;

            showIntro.run();
        });

        smaBtn.addActionListener(e -> {
            currentDifficulty[0] = "SMA";
            levelLabel.setText("Level - SMA | WASD / Arrow Keys | Enter to Interact");
            heldDirection[0] = 0;
            heldDirection[1] = 0;

            showIntro.run();
        });

        frame.add(mainPanel);
        cardLayout.show(mainPanel, "HomeMenu");
        frame.setVisible(true);
    }
}
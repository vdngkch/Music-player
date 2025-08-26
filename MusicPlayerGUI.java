import javax.swing.*;
import javax.sound.sampled.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;

public class MusicPlayerGUI extends JFrame {

    private Clip clip;
    private AudioInputStream audioInputStream;
    private File[] songs;
    private int currentSongIndex = 0;

    private JLabel songTitle;
    private JButton playButton, pauseButton, nextButton, prevButton;

    private boolean isPaused = false;
    private long pausePosition = 0;

    public MusicPlayerGUI() {
        setTitle("Spicetify");
        setSize(800, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(18, 18, 18)); // Spotify dark

        // Load songs
        File musicFolder = new File("songs");
        if (!musicFolder.exists() || !musicFolder.isDirectory()) {
            JOptionPane.showMessageDialog(this, "'songs' folder not found!", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        songs = musicFolder.listFiles((dir, name) -> name.toLowerCase().endsWith(".wav"));
        if (songs == null || songs.length == 0) {
            JOptionPane.showMessageDialog(this, "No .wav songs found in the 'songs' folder!", "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Sidebar (Playlist)
        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(24, 24, 24));
        sidebar.setPreferredSize(new Dimension(220, getHeight()));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel playlistLabel = new JLabel("   Playlist");
        playlistLabel.setForeground(Color.WHITE);
        playlistLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        sidebar.add(playlistLabel);

        for (File song : songs) {
            JLabel songLabel = new JLabel("   ♪ " + song.getName());
            songLabel.setForeground(Color.LIGHT_GRAY);
            sidebar.add(songLabel);
        }

        add(sidebar, BorderLayout.WEST);

        // Center (Player Display)
        JPanel center = new JPanel();
        center.setBackground(new Color(18, 18, 18));
        center.setLayout(new BorderLayout());

        songTitle = new JLabel("No Song Playing", SwingConstants.CENTER);
        songTitle.setForeground(Color.WHITE);
        songTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        center.add(songTitle, BorderLayout.CENTER);

        JPanel controls = new JPanel();
        controls.setBackground(new Color(18, 18, 18));

        prevButton = new JButton("⏮");
        playButton = new JButton("▶");
        pauseButton = new JButton("⏸");
        nextButton = new JButton("⏭");

        JButton[] buttons = {prevButton, playButton, pauseButton, nextButton};
        for (JButton b : buttons) {
            b.setBackground(new Color(30, 215, 96)); // Spotify green
            b.setForeground(Color.BLACK);
            b.setFont(new Font("SansSerif", Font.BOLD, 16));
            controls.add(b);
        }

        center.add(controls, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        // Button Listeners
        playButton.addActionListener(e -> playSong());
        pauseButton.addActionListener(e -> pauseOrResumeSong());
        nextButton.addActionListener(e -> nextSong());
        prevButton.addActionListener(e -> prevSong());
    }

    private void playSong() {
        stopCurrentClip();

        try {
            audioInputStream = AudioSystem.getAudioInputStream(songs[currentSongIndex]);
            clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            clip.start();
            songTitle.setText("Now Playing: " + songs[currentSongIndex].getName());
            isPaused = false;
        } catch (UnsupportedAudioFileException ex) {
             ex.printStackTrace();
             System.err.println("Unsupported audio file: " + ex.getMessage());
        } catch(IOException e){
            System.err.println("I/O error while loading the audio: " + e.getMessage());
        }catch(LineUnavailableException e){
            System.err.println("Audio line unavailable: " + e.getMessage());
        }
    }

    private void pauseOrResumeSong() {
        if (clip != null) {
            if (clip.isRunning()) {
                pausePosition = clip.getMicrosecondPosition();
                clip.stop();
                isPaused = true;
                songTitle.setText("Paused: " + songs[currentSongIndex].getName());
            } else if (isPaused) {
                clip.setMicrosecondPosition(pausePosition);
                clip.start();
                isPaused = false;
                songTitle.setText("Now Playing: " + songs[currentSongIndex].getName());
            }
        }
    }

    private void nextSong() {
        stopCurrentClip();
        currentSongIndex = (currentSongIndex + 1) % songs.length;
        playSong();
    }

    private void prevSong() {
        stopCurrentClip();
        currentSongIndex = (currentSongIndex - 1 + songs.length) % songs.length;
        playSong();
    }

    private void stopCurrentClip() {
        try {
            if (clip != null) {
                clip.stop();
                clip.close();
            }
            if (audioInputStream != null) {
                audioInputStream.close();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MusicPlayerGUI player = new MusicPlayerGUI();
            player.setVisible(true);
        });
    }
}
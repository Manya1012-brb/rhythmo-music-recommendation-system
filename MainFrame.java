import model.Playlist;
import model.Song;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import javax.sound.sampled.*; 
import java.io.File;          
import java.awt.event.*;
import java.util.List;
import java.util.stream.Collectors;

// Define colors locally instead of importing from LoginFrame
interface AppColors {
    Color BG = new Color(245, 247, 255);
    Color ACCENT = new Color(99, 102, 241);
    Color ACCENT2 = new Color(236, 72, 153);
    Color CARD = Color.WHITE;
    Color TEXT_DARK = new Color(30, 30, 60);
    Color TEXT_MID = new Color(100, 100, 140);
    Color SUCCESS = new Color(34, 197, 94);
}
public class MainFrame extends JFrame implements AppColors {

    private MusicLibrary library = new MusicLibrary();
    private RecommendationEngine engine = new RecommendationEngine(library);

    private DefaultListModel<Playlist> sidebarModel = new DefaultListModel<>();
    private JList<Playlist> sidebarList;
    private Playlist currentPlaylist;

    // Song table
    private DefaultTableModel tableModel;
    private JTable songTable;
    private JLabel playlistTitle;

    // Recommendation panel
    private JPanel recoListPanel;

    // Player bar
    private JLabel nowPlayingLabel;

    // Logged-in user
    private String username;
    private Clip clip;
    private boolean isPaused = false;
    private long clipPosition = 0;

    public MainFrame(String username) {
        this.username = username;
        setTitle("Rhythmo  —  " + username);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 680);
        setMinimumSize(new Dimension(860, 520));
        setLocationRelativeTo(null);

        seedPlaylists();
        buildUI();
        if (sidebarModel.getSize() > 0) {
            selectPlaylist(sidebarModel.getElementAt(0));
        }
    }

    // ── Seed data ────────────────────────────────────────────────────────────
    private void seedPlaylists() {
        Playlist p1 = new Playlist("Chill Vibes");
        List<Song> allSongs = library.getAll();
        if (allSongs.size() > 0) {
            p1.addSong(allSongs.get(0));
            if (allSongs.size() > 2) p1.addSong(allSongs.get(2));
            if (allSongs.size() > 6) p1.addSong(allSongs.get(6));
        }
        sidebarModel.addElement(p1);
        sidebarModel.addElement(new Playlist("Workout Mix"));
        sidebarModel.addElement(new Playlist("Late Night"));
    }
private void playAudio() {
    try {
        if (clip != null) {
            clip.stop();
            clip.close();
        }

        AudioInputStream audio =
            AudioSystem.getAudioInputStream(new File("audio.wav"));

        clip = AudioSystem.getClip();
        clip.open(audio);
        clip.start();

        isPaused = false;

    } catch (Exception e) {
        e.printStackTrace();
    }
}
    private void togglePause() {
    try {
        if (clip == null) return;

        if (!isPaused) {
            clipPosition = clip.getMicrosecondPosition();
            clip.stop();
            isPaused = true;
            nowPlayingLabel.setText("⏸ Paused");
        } else {
            clip.setMicrosecondPosition(clipPosition);
            clip.start();
            isPaused = false;
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
}
    private void playSelected() {
        int row = songTable.getSelectedRow();
        if (row < 0 || currentPlaylist == null) return;

        Song s = currentPlaylist.getSongs().get(row);

        playAudio();   // ⭐ ADDED LINE

    }

    // ── Build entire UI ──────────────────────────────────────────────────────
    private void buildUI() {
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildPlayerBar(), BorderLayout.SOUTH);
    }

    // ════════════════════════════════════════════════════════════════════════
    // SIDEBAR
    // ════════════════════════════════════════════════════════════════════════
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBackground(CARD);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1,
                new Color(220, 220, 240)));

        // App logo at top
        JLabel logo = new JLabel("Rhythmo");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(ACCENT);
        logo.setBorder(new EmptyBorder(18, 16, 8, 16));

        // User greeting (JLabel)
        JLabel userLabel = new JLabel("Hi, " + username );
        userLabel.setFont(new Font("Georgia", Font.PLAIN, 12));
        userLabel.setForeground(TEXT_MID);
        userLabel.setBorder(new EmptyBorder(0, 16, 12, 16));

        JLabel listHeader = new JLabel("YOUR PLAYLISTS");
        listHeader.setFont(new Font("Segoe UI", Font.BOLD, 10));
        listHeader.setForeground(TEXT_MID);
        listHeader.setBorder(new EmptyBorder(4, 16, 4, 16));

        // JList of playlists
        sidebarList = new JList<>(sidebarModel);
        sidebarList.setBackground(CARD);
        sidebarList.setForeground(TEXT_DARK);
        sidebarList.setFont(new Font("Georgia", Font.PLAIN, 14));
        sidebarList.setFixedCellHeight(42);
        sidebarList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sidebarList.setSelectionBackground(new Color(238, 240, 255));
        sidebarList.setSelectionForeground(ACCENT);
        sidebarList.setBorder(new EmptyBorder(4, 8, 4, 8));

        // ListSelectionListener
        sidebarList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && sidebarList.getSelectedValue() != null)
                selectPlaylist(sidebarList.getSelectedValue());
        });

        JScrollPane listScroll = new JScrollPane(sidebarList);
        listScroll.setBorder(null);

        // New Playlist button
        JButton newBtn = accentButton("+ New Playlist", ACCENT);
        newBtn.setMargin(new Insets(8, 12, 8, 12));
        newBtn.addActionListener(e -> showNewPlaylistDialog());

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(CARD);
        top.add(logo);
        top.add(userLabel);
        top.add(listHeader);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(CARD);
        bottom.setBorder(new EmptyBorder(8, 12, 12, 12));
        bottom.add(newBtn, BorderLayout.CENTER);

        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(listScroll, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    // ════════════════════════════════════════════════════════════════════════
    // CENTER (JTabbedPane)
    // ════════════════════════════════════════════════════════════════════════
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(BG);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(BG);
        tabs.addTab("Playlist", buildPlaylistTab());
        tabs.addTab("All Songs", buildLibraryTab());
        tabs.addTab("Recommended", buildRecoTab());

        center.add(tabs, BorderLayout.CENTER);
        return center;
    }

    // ── Tab 1: Playlist (JTable + controls) ─────────────────────────────────
    private JPanel buildPlaylistTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(BG);

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setBackground(BG);
        topBar.setBorder(new EmptyBorder(16, 18, 8, 18));

        playlistTitle = new JLabel("Select a playlist");
        playlistTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        playlistTitle.setForeground(TEXT_DARK);

        // Search field with DocumentListener
        JTextField searchField = new JTextField(16);
        searchField.setFont(new Font("Georgia", Font.PLAIN, 13));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 230), 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterSongs(searchField.getText()); }
            public void removeUpdate(DocumentEvent e) { filterSongs(searchField.getText()); }
            public void changedUpdate(DocumentEvent e) { filterSongs(searchField.getText()); }
        });

        topBar.add(playlistTitle, BorderLayout.WEST);
        topBar.add(searchField, BorderLayout.EAST);

        // JTable
        String[] cols = {"#", "Title", "Artist", "Genre", "Duration", "♥"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        songTable = new JTable(tableModel);
        songTable.setFont(new Font("Georgia", Font.PLAIN, 13));
        songTable.setRowHeight(40);
        songTable.setBackground(CARD);
        songTable.setForeground(TEXT_DARK);
        songTable.setSelectionBackground(new Color(238, 240, 255));
        songTable.setSelectionForeground(ACCENT);
        songTable.setGridColor(new Color(235, 235, 245));
        songTable.setShowVerticalLines(false);
        songTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        songTable.getTableHeader().setBackground(new Color(245, 245, 255));
        songTable.getTableHeader().setForeground(TEXT_MID);
        songTable.getColumnModel().getColumn(0).setMaxWidth(36);
        songTable.getColumnModel().getColumn(4).setMaxWidth(80);
        songTable.getColumnModel().getColumn(5).setMaxWidth(36);

        // Double-click to play
        songTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) playSelected();
            }
        });

        JScrollPane tableScroll = new JScrollPane(songTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 240)));
        tableScroll.getViewport().setBackground(CARD);

        // Button bar
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        btnBar.setBackground(BG);

        JButton addBtn = accentButton("+ Add Song", ACCENT);
        JButton removeBtn = accentButton("Remove", new Color(239, 68, 68));
        JButton likeBtn = accentButton("♥ Like", ACCENT2);
        JButton playBtn = accentButton("▶ Play", SUCCESS);

        addBtn.addActionListener(e -> showAddSongDialog());
        removeBtn.addActionListener(e -> removeSelectedSong());
        likeBtn.addActionListener(e -> toggleLike());
        playBtn.addActionListener(e -> playSelected());

        btnBar.add(addBtn);
        btnBar.add(removeBtn);
        btnBar.add(likeBtn);
        btnBar.add(playBtn);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(tableScroll, BorderLayout.CENTER);
        panel.add(btnBar, BorderLayout.SOUTH);
        return panel;
    }

    // ── Tab 2: Library (All songs + genre filter via JComboBox) ─────────────
    private JPanel buildLibraryTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(16, 18, 12, 18));

        JLabel header = new JLabel("All Songs in Library");
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(TEXT_DARK);

        // JComboBox for genre filter
        JComboBox<String> genreFilter = new JComboBox<>(
            new String[]{"All Genres", "Pop", "Hip-Hop", "Electronic", "R&B"});
        genreFilter.setFont(new Font("Georgia", Font.PLAIN, 13));
        genreFilter.setBackground(CARD);

        JPanel topRow = new JPanel(new BorderLayout(12, 0));
        topRow.setBackground(BG);
        topRow.add(header, BorderLayout.WEST);
        topRow.add(genreFilter, BorderLayout.EAST);

        // Library JList
        DefaultListModel<Song> libModel = new DefaultListModel<>();
        library.getAll().forEach(libModel::addElement);
        JList<Song> libList = new JList<>(libModel);
        libList.setFont(new Font("Georgia", Font.PLAIN, 13));
        libList.setFixedCellHeight(38);
        libList.setBackground(CARD);
        libList.setForeground(TEXT_DARK);
        libList.setSelectionBackground(new Color(238, 240, 255));
        libList.setSelectionForeground(ACCENT);

        // ItemListener on ComboBox
        genreFilter.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                String selected = (String) genreFilter.getSelectedItem();
                libModel.clear();
                library.getAll().stream()
                    .filter(s -> selected.equals("All Genres") ||
                                 s.getGenre().equals(selected))
                    .forEach(libModel::addElement);
            }
        });

        // Double-click song in library → add to current playlist
        libList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && currentPlaylist != null) {
                    Song s = libList.getSelectedValue();
                    if (s != null) {
                        currentPlaylist.addSong(s);
                        refreshTable();
                        refreshReco();
                        JOptionPane.showMessageDialog(MainFrame.this,
                            "\"" + s.getTitle() + "\" added to " + currentPlaylist.getName(),
                            "Added", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        });

        JScrollPane scroll = new JScrollPane(libList);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 240)));

        JLabel hint = new JLabel("Double-click a song to add it to the current playlist");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setForeground(TEXT_MID);

        panel.add(topRow, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(hint, BorderLayout.SOUTH);
        return panel;
    }

    // ── Tab 3: Recommendations ───────────────────────────────────────────────
    private JPanel buildRecoTab() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG);
        outer.setBorder(new EmptyBorder(16, 18, 12, 18));

        JLabel header = new JLabel("Recommended for you");
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(TEXT_DARK);
        header.setBorder(new EmptyBorder(0, 0, 12, 0));

        recoListPanel = new JPanel();
        recoListPanel.setLayout(new BoxLayout(recoListPanel, BoxLayout.Y_AXIS));
        recoListPanel.setBackground(BG);

        JScrollPane scroll = new JScrollPane(recoListPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);

        outer.add(header, BorderLayout.NORTH);
        outer.add(scroll, BorderLayout.CENTER);
        return outer;
    }

    // ── Player bar at bottom ─────────────────────────────────────────────────
    private JPanel buildPlayerBar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 240)),
            new EmptyBorder(10, 20, 10, 20)
        ));
        bar.setPreferredSize(new Dimension(0, 70));

        nowPlayingLabel = new JLabel("Nothing playing — double-click a song to play");
        nowPlayingLabel.setFont(new Font("Georgia", Font.PLAIN, 13));
        nowPlayingLabel.setForeground(TEXT_MID);


        // Control buttons
        JButton prevBtn = iconButton("⏮");
        JButton playBtn = iconButton("▶");
        playBtn.setForeground(ACCENT);
        playBtn.addActionListener(e -> togglePause());
        playBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JButton nextBtn = iconButton("⏭");

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        controls.setOpaque(false);
        controls.add(prevBtn);
        controls.add(playBtn);
        controls.add(nextBtn);

        JPanel centerPart = new JPanel(new BorderLayout(0, 4));
        centerPart.setOpaque(false);
        centerPart.add(controls, BorderLayout.NORTH);

        bar.add(nowPlayingLabel, BorderLayout.WEST);
        bar.add(centerPart, BorderLayout.CENTER);

        return bar;
    }

    // ════════════════════════════════════════════════════════════════════════
    // ACTIONS
    // ════════════════════════════════════════════════════════════════════════

    private void selectPlaylist(Playlist p) {
        currentPlaylist = p;
        playlistTitle.setText(p.getName());
        sidebarList.setSelectedValue(p, true);
        refreshTable();
        refreshReco();
    }

    private void refreshTable() {
        if (currentPlaylist == null) return;
        tableModel.setRowCount(0);
        List<Song> songs = currentPlaylist.getSongs();
        for (int i = 0; i < songs.size(); i++) {
            Song s = songs.get(i);
            tableModel.addRow(new Object[]{
                i + 1, s.getTitle(), s.getArtist(), s.getGenre(),
                s.getFormattedDuration(), s.isLiked() ? "♥" : "♡"
            });
        }
    }

    private void filterSongs(String q) {
        if (currentPlaylist == null) return;
        tableModel.setRowCount(0);
        List<Song> list = q.isEmpty() ? currentPlaylist.getSongs()
                : currentPlaylist.getSongs().stream()
                    .filter(s -> s.getTitle().toLowerCase().contains(q.toLowerCase())
                              || s.getArtist().toLowerCase().contains(q.toLowerCase()))
                    .collect(Collectors.toList());
        int i = 1;
        for (Song s : list) {
            tableModel.addRow(new Object[]{i++, s.getTitle(), s.getArtist(), s.getGenre(),
                s.getFormattedDuration(), s.isLiked() ? "♥" : "♡"});
        }
    }

    private void refreshReco() {
        if (recoListPanel == null) return;
        recoListPanel.removeAll();
        if (currentPlaylist == null) return;
        List<Song> recs = engine.recommend(currentPlaylist, 8);
        for (Song s : recs) {
            recoListPanel.add(buildRecoCard(s));
        }
        recoListPanel.revalidate();
        recoListPanel.repaint();
    }

    private JPanel buildRecoCard(Song song) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 240), 1, true),
            new EmptyBorder(12, 16, 12, 16)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));

        JLabel title = new JLabel(song.getTitle());
        title.setFont(new Font("SansSerif", Font.BOLD, 13));
        title.setForeground(TEXT_DARK);

        JLabel artist = new JLabel(song.getArtist() + " · " + song.getGenre());
        artist.setFont(new Font("SansSerif", Font.PLAIN, 12));
        artist.setForeground(TEXT_MID);

        JPanel info = new JPanel(new GridLayout(2, 1, 0, 2));
        info.setOpaque(false);
        info.add(title);
        info.add(artist);

        JButton addBtn = accentButton("+ Add", ACCENT);
        addBtn.addActionListener(e -> {
            if (currentPlaylist != null) {
                currentPlaylist.addSong(song);
                refreshTable();
                refreshReco();
            }
        });

        card.add(info, BorderLayout.CENTER);
        card.add(addBtn, BorderLayout.EAST);

        // Hover effect
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { 
                card.setBackground(new Color(248, 248, 255)); 
            }
            public void mouseExited(MouseEvent e) { 
                card.setBackground(CARD); 
            }
        });

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG);
        wrapper.setBorder(new EmptyBorder(0, 0, 6, 0));
        wrapper.add(card);
        return wrapper;
    }


    // ── Dialogs ──────────────────────────────────────────────────────────────

    private void showNewPlaylistDialog() {
        JDialog dialog = new JDialog(this, "New Playlist", true);
        dialog.setSize(320, 160);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(CARD);

        JPanel inner = new JPanel(new GridLayout(3, 1, 0, 8));
        inner.setBorder(new EmptyBorder(18, 20, 12, 20));
        inner.setBackground(CARD);

        JLabel lbl = new JLabel("Playlist name:");
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(TEXT_DARK);

        JTextField nameField = new JTextField();
        nameField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        nameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 230), 1),
            new EmptyBorder(6, 10, 6, 10)));

        JButton create = accentButton("Create", ACCENT);
        create.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (!name.isEmpty()) {
                Playlist p = new Playlist(name);
                sidebarModel.addElement(p);
                selectPlaylist(p);
            }
            dialog.dispose();
        });

        inner.add(lbl);
        inner.add(nameField);
        inner.add(create);
        dialog.add(inner);
        dialog.setVisible(true);
    }

    private void showAddSongDialog() {
        if (currentPlaylist == null) return;
        List<Song> available = library.getAll().stream()
            .filter(s -> !currentPlaylist.getSongs().contains(s))
            .collect(Collectors.toList());
        if (available.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All songs are already added!", "Info",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        JList<Song> picker = new JList<>(available.toArray(new Song[0]));
        picker.setFont(new Font("SansSerif", Font.PLAIN, 13));
        picker.setFixedCellHeight(34);
        picker.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        int result = JOptionPane.showConfirmDialog(this,
            new JScrollPane(picker), "Add Songs to \"" + currentPlaylist.getName() + "\"",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            for (Song s : picker.getSelectedValuesList()) {
                currentPlaylist.addSong(s);
            }
            refreshTable();
            refreshReco();
        }
    }

    private void removeSelectedSong() {
        int row = songTable.getSelectedRow();
        if (row >= 0 && currentPlaylist != null) {
            currentPlaylist.removeSong(currentPlaylist.getSongs().get(row));
            refreshTable();
            refreshReco();
        }
    }

    private void toggleLike() {
        int row = songTable.getSelectedRow();
        if (row >= 0 && currentPlaylist != null) {
            Song s = currentPlaylist.getSongs().get(row);
            s.setLiked(!s.isLiked());
            refreshTable();
        }
    }
    // ── UI helpers ───────────────────────────────────────────────────────────
    private JButton accentButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(7, 14, 7, 14));
        return b;
    }

    private JButton iconButton(String icon) {
        JButton b = new JButton(icon);
        b.setFont(new Font("SansSerif", Font.PLAIN, 15));
        b.setForeground(TEXT_DARK);
        b.setBackground(null);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
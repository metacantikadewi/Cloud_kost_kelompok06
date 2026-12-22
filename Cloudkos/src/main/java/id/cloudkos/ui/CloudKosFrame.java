package id.cloudkos.ui;

import id.cloudkos.exception.DomainException;
import id.cloudkos.model.DashboardSummary;
import id.cloudkos.model.DetailTagihan;
import id.cloudkos.model.Kamar;
import id.cloudkos.model.Keluhan;
import id.cloudkos.model.Penghuni;
import id.cloudkos.model.Pengguna;
import id.cloudkos.model.Role;
import id.cloudkos.model.TipeKamar;
import id.cloudkos.model.UserSession;
import id.cloudkos.repository.SewaRepository.LeaseRow;
import id.cloudkos.repository.TagihanRepository.BillSummary;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/** Jendela utama dan alur antarmuka Cloud Kos menggunakan Java Swing. */
public final class CloudKosFrame extends JFrame {
    private static final Locale INDONESIAN = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(INDONESIAN);
    private final AppContext context;
    private final JPanel root = new JPanel(new CardLayout());
    private UserSession session;
    private JPanel workspacePanel;
    private JPanel workspaceContent;
    private JLabel activityLabel;
    private JButton selectedNavigation;

    public CloudKosFrame(AppContext context) {
        super("Cloud Kos");
        this.context = context;
        SwingTheme.install();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 700));
        setSize(1320, 820);
        setLocationRelativeTo(null);
        setContentPane(root);
        root.add(createLoginPanel(), "login");
        showCard("login");
    }

    private JPanel createLoginPanel() {
        JPanel backdrop = new JPanel(new GridLayout(1, 1));
        backdrop.setBackground(SwingTheme.IVORY);
        JPanel card = new JPanel(new GridLayout(1, 2));
        card.setBackground(SwingTheme.PAPER);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 223)),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));

        JPanel brand = new JPanel();
        brand.setBackground(SwingTheme.SAGE);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(72, 54, 60, 54));
        JLabel mark = new JLabel("CLOUD KOS");
        mark.setFont(new Font("Segoe UI", Font.BOLD, 15));
        mark.setForeground(Color.WHITE);
        JLabel title = new JLabel("<html>Kelola hunian,<br> dengan lebih tenang.</html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 33));
        title.setForeground(Color.WHITE);
        JLabel copy = new JLabel("<html>Satu ruang untuk kamar, penghuni, tagihan,<br>"
                + "dan keluhan. Dirancang untuk membantu<br>pengelola tetap rapi setiap hari.</html>");
        copy.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        copy.setForeground(new Color(239, 244, 238));
        brand.add(mark);
        brand.add(Box.createVerticalStrut(54));
        brand.add(title);
        brand.add(Box.createVerticalStrut(22));
        brand.add(copy);

        JPanel form = new JPanel();
        form.setBackground(SwingTheme.PAPER);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(78, 70, 65, 70));
        JLabel welcome = new JLabel("Selamat datang");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcome.setForeground(SwingTheme.TEXT);
        JLabel subtitle = new JLabel("Masuk ke akun pengelola Cloud Kos Anda.");
        subtitle.setForeground(SwingTheme.MUTED);
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        styleInput(username);
        styleInput(password);
        JLabel error = new JLabel(" ");
        error.setForeground(new Color(166, 74, 74));
        JButton login = SwingTheme.button("Masuk ke dashboard", true);
        login.setAlignmentX(Component.LEFT_ALIGNMENT);
        username.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        password.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        login.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        form.add(welcome);
        form.add(Box.createVerticalStrut(9));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(32));
        form.add(fieldLabel("Username"));
        form.add(Box.createVerticalStrut(7));
        form.add(username);
        form.add(Box.createVerticalStrut(17));
        form.add(fieldLabel("Kata sandi"));
        form.add(Box.createVerticalStrut(7));
        form.add(password);
        form.add(Box.createVerticalStrut(8));
        form.add(error);
        form.add(Box.createVerticalStrut(6));
        form.add(login);
        form.add(Box.createVerticalStrut(20));
        JLabel note = new JLabel("Akses khusus pemilik dan pengelola kos.");
        note.setForeground(SwingTheme.MUTED);
        form.add(note);

        ActionListener submit = event -> {
            char[] chars = password.getPassword();
            String name = username.getText();
            login.setEnabled(false);
            login.setText("Memeriksa akun...");
            error.setText(" ");
            runAsync(() -> {
                try {
                    return context.auth().login(name, chars);
                } finally {
                    java.util.Arrays.fill(chars, '\0');
                }
            }, activeSession -> {
                password.setText("");
                session = activeSession;
                showWorkspace();
            }, failure -> {
                error.setText(html(failure.getMessage()));
                password.setText("");
                login.setEnabled(true);
                login.setText("Masuk ke dashboard");
            });
        };
        login.addActionListener(submit);
        username.addActionListener(submit);
        password.addActionListener(submit);
        card.add(brand);
        card.add(form);
        backdrop.add(card);
        backdrop.setBorder(new EmptyBorder(55, 75, 55, 75));
        return backdrop;
    }

    private void showWorkspace() {
        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(SwingTheme.IVORY);
        shell.add(createSidebar(), BorderLayout.WEST);
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(SwingTheme.IVORY);
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(SwingTheme.PAPER);
        topbar.setBorder(new EmptyBorder(18, 30, 18, 30));
        JLabel topTitle = new JLabel("Ruang kendali kos Anda");
        topTitle.setForeground(new Color(82, 94, 84));
        activityLabel = new JLabel("Siap");
        activityLabel.setForeground(SwingTheme.MUTED);
        JLabel connected = new JLabel("TERHUBUNG");
        connected.setForeground(SwingTheme.SAGE);
        topbar.add(topTitle, BorderLayout.WEST);
        topbar.add(activityLabel, BorderLayout.CENTER);
        topbar.add(connected, BorderLayout.EAST);
        workspaceContent = new JPanel(new BorderLayout());
        workspaceContent.setBackground(SwingTheme.IVORY);
        main.add(topbar, BorderLayout.NORTH);
        main.add(workspaceContent, BorderLayout.CENTER);
        shell.add(main, BorderLayout.CENTER);
        if (workspacePanel != null) {
            root.remove(workspacePanel);
        }
        workspacePanel = shell;
        root.add(workspacePanel, "workspace");
        showCard("workspace");
        showPage("dashboard");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(SwingTheme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(238, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(26, 17, 18, 17));
        JLabel brand = new JLabel("CLOUD KOS");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 15));
        brand.setForeground(SwingTheme.SAGE_DARK);
        JLabel caption = new JLabel("RUANG PENGELOLA");
        caption.setFont(new Font("Segoe UI", Font.BOLD, 10));
        caption.setForeground(new Color(126, 91, 119));
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(caption);
        sidebar.add(Box.createVerticalStrut(17));
        sidebar.add(new JSeparator());
        sidebar.add(Box.createVerticalStrut(12));
        addNavigation(sidebar, "Ringkasan", "dashboard");
        addNavigation(sidebar, "Kamar", "rooms");
        addNavigation(sidebar, "Penghuni", "occupants");
        addNavigation(sidebar, "Sewa", "leases");
        addNavigation(sidebar, "Tagihan & laporan", "bills");
        addNavigation(sidebar, "Pembayaran", "payments");
        addNavigation(sidebar, "Keluhan", "complaints");
        sidebar.add(Box.createVerticalGlue());
        if (session.role() == Role.ADMIN) {
            addNavigation(sidebar, "Pengguna", "users");
            addNavigation(sidebar, "Tipe kamar", "roomTypes");
        }
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(new JSeparator());
        sidebar.add(Box.createVerticalStrut(12));
        JLabel user = new JLabel(session.username() + "  ·  " + session.role());
        user.setForeground(SwingTheme.SAGE_DARK);
        user.setFont(SwingTheme.BODY_BOLD);
        user.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(user);
        sidebar.add(Box.createVerticalStrut(8));
        JButton logout = new JButton("Keluar dari akun");
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        SwingTheme.styleFlatButton(logout, new Color(241, 211, 226), SwingTheme.SAGE_DARK);
        logout.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        logout.addActionListener(event -> {
            context.auth().logout();
            session = null;
            selectedNavigation = null;
            showCard("login");
        });
        sidebar.add(logout);
        return sidebar;
    }

    private void addNavigation(JPanel sidebar, String title, String key) {
        JButton button = new JButton(title);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        SwingTheme.styleFlatButton(button, SwingTheme.NAV_BUTTON, SwingTheme.SAGE_DARK);
        button.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 10));
        if ("dashboard".equals(key)) {
            selectedNavigation = button;
            SwingTheme.styleFlatButton(button, SwingTheme.SAGE, Color.WHITE);
            button.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 10));
        }
        button.addActionListener(event -> {
            if (selectedNavigation != null && selectedNavigation != button) {
                SwingTheme.styleFlatButton(
                        selectedNavigation, SwingTheme.NAV_BUTTON, SwingTheme.SAGE_DARK);
                selectedNavigation.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 10));
            }
            selectedNavigation = button;
            SwingTheme.styleFlatButton(button, SwingTheme.SAGE, Color.WHITE);
            button.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 10));
            showPage(key);
        });
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(3));
    }

    private void showPage(String key) {
        if (workspaceContent == null) {
            return;
        }
        JPanel page = switch (key) {
            case "dashboard" -> dashboardPage();
            case "rooms" -> roomsPage();
            case "occupants" -> occupantsPage();
            case "leases" -> leasesPage();
            case "bills" -> billsPage();
            case "payments" -> paymentsPage();
            case "complaints" -> complaintsPage();
            case "users" -> usersPage();
            case "roomTypes" -> roomTypesPage();
            default -> throw new IllegalArgumentException("Layar tidak dikenal.");
        };
        workspaceContent.removeAll();
        workspaceContent.add(page, BorderLayout.CENTER);
        workspaceContent.revalidate();
        workspaceContent.repaint();
    }

    private JPanel dashboardPage() {
        JPanel page = createPage("Ringkasan", "Gambaran singkat kondisi kos Anda hari ini.");
        JPanel metrics = new JPanel(new GridLayout(1, 4, 14, 14));
        metrics.setOpaque(false);
        JLabel[] values = new JLabel[4];
        JPanel[] cards = new JPanel[4];
        String[] names = {"Kamar kosong", "Kamar terisi", "Belum lunas bulan ini", "Keluhan baru"};
        String[] notes = {"Siap disewakan", "Sedang disewa", "Tagihan berjalan", "Perlu ditindaklanjuti"};
        Color[] colors = {SwingTheme.MINT, SwingTheme.LAVENDER, SwingTheme.PEACH, SwingTheme.BLUSH};
        for (int i = 0; i < names.length; i++) {
            cards[i] = metricCard(names[i], notes[i], colors[i]);
            values[i] = (JLabel) cards[i].getClientProperty("valueLabel");
            metrics.add(cards[i]);
        }
        JPanel welcome = new JPanel(new BorderLayout());
        welcome.setBackground(SwingTheme.PAPER);
        welcome.setBorder(SwingTheme.CARD_BORDER);
        JLabel welcomeTitle = new JLabel("Semua kebutuhan kos dalam satu tempat");
        welcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
        JLabel welcomeText = new JLabel("Gunakan menu di samping untuk mengelola kamar, penghuni, tagihan, dan keluhan.");
        welcomeText.setForeground(SwingTheme.MUTED);
        welcome.add(welcomeTitle, BorderLayout.NORTH);
        welcome.add(welcomeText, BorderLayout.CENTER);
        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(metrics, BorderLayout.NORTH);
        body.add(welcome, BorderLayout.CENTER);
        pageBody(page).add(body, BorderLayout.CENTER);
        runAsync(() -> context.dashboard().summary(session, YearMonth.now()), summary -> {
            values[0].setText(Long.toString(summary.emptyRooms()));
            values[1].setText(Long.toString(summary.occupiedRooms()));
            values[2].setText(rupiah(summary.unpaidThisMonth()));
            values[3].setText(Long.toString(summary.newComplaints()));
            ((JLabel) cards[0].getClientProperty("noteLabel"))
                    .setText(summary.repairRooms() + " kamar dalam perbaikan");
        });
        return page;
    }

    private JPanel roomsPage() {
        JPanel page = createPage("Kamar", "Pantau ketersediaan, tipe, tarif, dan penghuni aktif.");
        JComboBox<String> status = new JComboBox<>(new String[]{"Semua status", "KOSONG", "TERISI", "PERBAIKAN"});
        JComboBox<TipeKamar> type = new JComboBox<>();
        JTextField number = new JTextField(13);
        number.setToolTipText("Cari nomor kamar");
        JButton apply = SwingTheme.button("Terapkan filter", false);
        JButton reload = SwingTheme.button("Muat ulang", false);
        JTable table = newTable("ID", "Nomor", "Tipe", "Harga sewa", "Status", "Penghuni aktif");
        Runnable refresh = () -> {
            String state = status.getSelectedIndex() == 0 ? null : (String) status.getSelectedItem();
            TipeKamar selected = (TipeKamar) type.getSelectedItem();
            runAsync(() -> context.rooms().list(
                            session, state, selected == null ? null : selected.id(), number.getText()),
                    rows -> setRows(table, rows.stream().map(room -> new Object[]{
                            room.id(), room.nomor(), room.namaTipe(), rupiah(room.hargaSewa()),
                            room.status(), room.namaPenghuni() == null ? "—" : room.namaPenghuni()
                    }).toArray(Object[][]::new)));
        };
        apply.addActionListener(event -> refresh.run());
        reload.addActionListener(event -> refresh.run());
        type.setRenderer(this.<TipeKamar>renderer(item -> item == null ? "Semua tipe" : item.nama()));
        runAsync(() -> context.roomTypes().list(session), rows -> {
            DefaultComboBoxModel<TipeKamar> model = new DefaultComboBoxModel<>();
            model.addElement(null);
            rows.forEach(model::addElement);
            type.setModel(model);
            refresh.run();
        });
        addToolbar(page, toolbar(number, status, type, apply, reload));
        addCenter(page, tablePanel(table));
        return page;
    }

    private JPanel occupantsPage() {
        JPanel page = createPage("Penghuni", "Kelola data penghuni dan informasi kontaknya.");
        JTextField name = new JTextField(13);
        name.setToolTipText("Cari nama");
        JTextField nik = new JTextField(14);
        nik.setToolTipText("Cari NIK");
        JButton search = SwingTheme.button("Cari", false);
        JButton add = SwingTheme.button("Tambah penghuni", true);
        JButton edit = SwingTheme.button("Ubah data", false);
        JButton delete = SwingTheme.button("Hapus", false);
        JTable table = newTable("ID", "Nama", "NIK", "Nomor HP");
        Runnable refresh = () -> runAsync(
                () -> context.occupants().search(session, name.getText(), nik.getText()),
                rows -> setRows(table, rows.stream().map(person -> new Object[]{
                        person.id(), person.nama(), person.nik(), person.noHp()
                }).toArray(Object[][]::new)));
        search.addActionListener(event -> refresh.run());
        add.addActionListener(event -> occupantDialog(null, refresh));
        edit.addActionListener(event -> {
            Penghuni selected = selectedOccupant(table);
            if (selected == null) {
                info("Pilih penghuni yang akan diubah.");
            } else {
                occupantDialog(selected, refresh);
            }
        });
        delete.addActionListener(event -> {
            Integer id = selectedId(table);
            if (id == null) {
                info("Pilih penghuni yang akan dihapus.");
            } else if (confirm("Hapus data penghuni terpilih?")) {
                runAsync(() -> {
                    context.occupants().delete(session, id);
                    return null;
                }, ignored -> refresh.run());
            }
        });
        refresh.run();
        addToolbar(page, toolbar(name, nik, search, add, edit, delete));
        addCenter(page, tablePanel(table));
        return page;
    }

    private void occupantDialog(Penghuni selected, Runnable refresh) {
        JTextField name = new JTextField(selected == null ? "" : selected.nama(), 24);
        JTextField nik = new JTextField(selected == null ? "" : selected.nik(), 24);
        JTextField phone = new JTextField(selected == null ? "" : selected.noHp(), 24);
        JPanel form = formPanel(
                new String[]{"Nama lengkap", "NIK (16 angka)", "Nomor HP"},
                new JComponent[]{name, nik, phone});
        if (confirmForm(selected == null ? "Daftarkan penghuni" : "Ubah data penghuni", form)) {
            runAsync(() -> {
                if (selected == null) {
                    context.occupants().register(session, name.getText(), nik.getText(), phone.getText());
                } else {
                    context.occupants().update(session,
                            new Penghuni(selected.id(), name.getText(), nik.getText(), phone.getText()));
                }
                return null;
            }, ignored -> refresh.run());
        }
    }

    private JPanel leasesPage() {
        JPanel page = createPage("Sewa", "Sewakan kamar kosong dan akhiri sewa dengan tanggal yang tercatat.");
        JButton create = SwingTheme.button("Buat sewa", true);
        JButton end = SwingTheme.button("Akhiri sewa terpilih", false);
        JButton reload = SwingTheme.button("Muat ulang", false);
        JTable table = newTable("ID sewa", "Penghuni", "Kamar", "Tanggal masuk", "Sewa per bulan");
        Runnable refresh = () -> runAsync(() -> context.leases().listActive(session),
                rows -> setRows(table, rows.stream().map(lease -> new Object[]{
                        lease.id(), lease.occupantName(), lease.roomNumber(),
                        date(lease.startDate()), rupiah(lease.monthlyRent())
                }).toArray(Object[][]::new)));
        create.addActionListener(event -> runAsync(
                () -> new LeaseOptions(
                        context.occupants().withoutActiveLease(session),
                        context.rooms().list(session, "KOSONG", null, null)),
                options -> createLeaseDialog(options, refresh)));
        end.addActionListener(event -> {
            Integer id = selectedId(table);
            if (id == null) {
                info("Pilih sewa aktif yang akan diakhiri.");
                return;
            }
            JTextField date = new JTextField(LocalDate.now().toString(), 20);
            if (confirmForm("Akhiri sewa", formPanel(
                    new String[]{"Tanggal keluar (yyyy-MM-dd)"}, new JComponent[]{date}))) {
                try {
                    LocalDate endDate = LocalDate.parse(date.getText().trim());
                    runAsync(() -> {
                        context.leases().end(session, id, endDate);
                        return null;
                    }, ignored -> refresh.run());
                } catch (RuntimeException exception) {
                    showError("Tanggal keluar harus berformat yyyy-MM-dd.", exception);
                }
            }
        });
        reload.addActionListener(event -> refresh.run());
        refresh.run();
        addToolbar(page, toolbar(create, end, reload));
        addCenter(page, tablePanel(table));
        return page;
    }

    private void createLeaseDialog(LeaseOptions options, Runnable refresh) {
        if (options.occupants().isEmpty() || options.rooms().isEmpty()) {
            info(options.rooms().isEmpty()
                    ? "Belum ada kamar berstatus KOSONG untuk disewakan."
                    : "Semua penghuni sudah memiliki sewa aktif.");
            return;
        }
        JComboBox<Penghuni> occupant = new JComboBox<>(options.occupants().toArray(Penghuni[]::new));
        occupant.setRenderer(this.<Penghuni>renderer(
                item -> item == null ? "Pilih penghuni" : item.nama() + " · " + item.nik()));
        JComboBox<Kamar> room = new JComboBox<>(options.rooms().toArray(Kamar[]::new));
        room.setRenderer(this.<Kamar>renderer(
                item -> item == null ? "Pilih kamar" : item.nomor() + " · " + item.namaTipe()));
        JTextField start = new JTextField(LocalDate.now().toString(), 18);
        JPanel form = formPanel(
                new String[]{"Penghuni", "Kamar kosong", "Tanggal masuk (yyyy-MM-dd)"},
                new JComponent[]{occupant, room, start});
        if (confirmForm("Buat sewa baru", form)) {
            try {
                LocalDate startDate = LocalDate.parse(start.getText().trim());
                Penghuni selectedOccupant = (Penghuni) occupant.getSelectedItem();
                Kamar selectedRoom = (Kamar) room.getSelectedItem();
                runAsync(() -> context.leases().create(
                        session, selectedOccupant.id(), selectedRoom.id(), startDate),
                        ignored -> refresh.run());
            } catch (RuntimeException exception) {
                showError("Tanggal masuk atau pilihan sewa tidak valid.", exception);
            }
        }
    }

    private JPanel billsPage() {
        JPanel page = createPage("Tagihan & laporan", "Generate tagihan, tinjau rincian, dan cetak laporan per periode.");
        JTextField period = new JTextField(YearMonth.now().toString(), 8);
        JComboBox<String> status = new JComboBox<>(new String[]{"Semua status", "BELUM", "CICIL", "LUNAS"});
        JButton filter = SwingTheme.button("Terapkan", false);
        JButton generate = SwingTheme.button("Generate bulanan", true);
        JButton details = SwingTheme.button("Lihat rincian", false);
        JButton preview = SwingTheme.button("Pratinjau / cetak", false);
        JButton csv = SwingTheme.button("Ekspor CSV", false);
        JTable table = billTable();
        Runnable refresh = () -> {
            YearMonth month;
            try {
                month = period.getText().isBlank() ? null : YearMonth.parse(period.getText().trim());
            } catch (RuntimeException exception) {
                showError("Periode harus berformat yyyy-MM.", exception);
                return;
            }
            String selectedStatus = status.getSelectedIndex() == 0 ? null : (String) status.getSelectedItem();
            runAsync(() -> context.bills().list(session, month, selectedStatus),
                    rows -> setBillRows(table, rows));
        };
        filter.addActionListener(event -> refresh.run());
        generate.addActionListener(event -> generationDialog(refresh));
        details.addActionListener(event -> {
            Integer id = selectedId(table);
            if (id == null) {
                info("Pilih tagihan untuk melihat rincian.");
            } else {
                runAsync(() -> context.bills().details(session, id), rows -> showBillDetails(id, rows));
            }
        });
        preview.addActionListener(event -> {
            try {
                YearMonth month = YearMonth.parse(period.getText().trim());
                runAsync(() -> context.bills().list(session, month, null),
                        rows -> reportPreview("Laporan tagihan periode " + month,
                                billReportText(month, rows)));
            } catch (RuntimeException exception) {
                showError("Periode laporan harus berformat yyyy-MM.", exception);
            }
        });
        csv.addActionListener(event -> exportCsv(period.getText()));
        refresh.run();
        addToolbar(page, toolbar(period, status, filter, generate, details, preview, csv));
        addCenter(page, tablePanel(table));
        return page;
    }

    private void generationDialog(Runnable refresh) {
        JTextField period = new JTextField(YearMonth.now().toString(), 20);
        JTextField due = new JTextField(LocalDate.now().plusDays(7).toString(), 20);
        JTextField electricityQty = new JTextField("1", 20);
        JTextField electricityRate = new JTextField("", 20);
        JTextField laundryQty = new JTextField("1", 20);
        JTextField laundryRate = new JTextField("", 20);
        JPanel form = formPanel(
                new String[]{"Periode (yyyy-MM)", "Jatuh tempo (yyyy-MM-dd)",
                        "Kuantitas listrik", "Tarif listrik", "Kuantitas laundry", "Tarif laundry"},
                new JComponent[]{period, due, electricityQty, electricityRate, laundryQty, laundryRate});
        if (!confirmForm("Generate tagihan bulanan", form)) {
            return;
        }
        try {
            YearMonth month = YearMonth.parse(period.getText().trim());
            LocalDate dueDate = LocalDate.parse(due.getText().trim());
            runAsync(() -> context.bills().generateMonthly(
                            session, month, dueDate,
                            decimal(electricityQty.getText()), decimal(electricityRate.getText()),
                            decimal(laundryQty.getText()), decimal(laundryRate.getText())),
                    result -> {
                        info("Tagihan baru: " + result.created() + " · dilewati: " + result.skipped());
                        refresh.run();
                    });
        } catch (RuntimeException exception) {
            showError("Periksa format periode, tanggal, kuantitas, dan tarif.", exception);
        }
    }

    private void showBillDetails(int billId, List<DetailTagihan> details) {
        StringBuilder text = new StringBuilder("Rincian tagihan #").append(billId).append("\n\n");
        for (DetailTagihan detail : details) {
            text.append(detail.jenis()).append("  ")
                    .append(detail.kuantitas()).append(" × ").append(rupiah(detail.tarif()))
                    .append(" = ").append(rupiah(detail.kuantitas().multiply(detail.tarif())))
                    .append('\n');
        }
        JOptionPane.showMessageDialog(this, text.toString(), "Rincian tagihan", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel paymentsPage() {
        JPanel page = createPage("Pembayaran", "Catat pembayaran penuh atau cicilan dan cetak bukti.");
        JButton reload = SwingTheme.button("Muat tagihan belum lunas", false);
        JButton pay = SwingTheme.button("Catat pembayaran", true);
        JTable table = billTable();
        Runnable refresh = () -> runAsync(
                () -> context.bills().list(session, null, null).stream()
                        .filter(bill -> bill.remaining().signum() > 0).toList(),
                rows -> setBillRows(table, rows));
        reload.addActionListener(event -> refresh.run());
        pay.addActionListener(event -> {
            BillSummary bill = selectedBill(table);
            if (bill == null) {
                info("Pilih tagihan yang akan dibayar.");
            } else {
                paymentDialog(bill, refresh);
            }
        });
        refresh.run();
        addToolbar(page, toolbar(reload, pay));
        addCenter(page, tablePanel(table));
        return page;
    }

    private void paymentDialog(BillSummary bill, Runnable refresh) {
        JTextField amount = new JTextField(bill.remaining().toPlainString(), 20);
        JPanel form = formPanel(
                new String[]{"Tagihan", "Penghuni", "Kamar", "Sisa", "Jumlah dibayar"},
                new JComponent[]{
                        readOnlyLabel("#" + bill.billId() + " · " + bill.period()),
                        readOnlyLabel(bill.occupantName()),
                        readOnlyLabel(bill.roomNumber()),
                        readOnlyLabel(rupiah(bill.remaining())),
                        amount});
        if (!confirmForm("Catat pembayaran", form)) {
            return;
        }
        try {
            BigDecimal payment = decimal(amount.getText());
            LocalDate date = LocalDate.now();
            runAsync(() -> context.payments().record(session, bill.billId(), date, payment),
                    paymentId -> {
                        refresh.run();
                        runAsync(() -> context.payments().remaining(session, bill.billId()), remaining -> {
                            String receipt = "CLOUD KOS — BUKTI PEMBAYARAN\n\n"
                                    + "Nomor pembayaran: " + paymentId + "\n"
                                    + "Penghuni: " + bill.occupantName() + "\n"
                                    + "Kamar: " + bill.roomNumber() + "\n"
                                    + "Tagihan: #" + bill.billId() + " · " + bill.period() + "\n"
                                    + "Tanggal: " + date + "\n"
                                    + "Jumlah dibayar: " + rupiah(payment) + "\n"
                                    + "Sisa tagihan: " + rupiah(remaining) + "\n\n"
                                    + "Terima kasih. Simpan bukti ini untuk arsip Anda.";
                            reportPreview("Bukti pembayaran #" + paymentId, receipt);
                        });
                    });
        } catch (RuntimeException exception) {
            showError("Jumlah pembayaran tidak valid.", exception);
        }
    }

    private JPanel complaintsPage() {
        JPanel page = createPage("Keluhan", "Catat keluhan per kamar dan tindak lanjuti secara bertahap.");
        JComboBox<String> status = new JComboBox<>(new String[]{"Semua status", "BARU", "DIPROSES", "SELESAI"});
        JButton filter = SwingTheme.button("Terapkan", false);
        JButton report = SwingTheme.button("Catat keluhan", true);
        JButton advance = SwingTheme.button("Majukan status", false);
        JTable table = newTable("ID", "Kamar", "Deskripsi", "Tanggal laporan", "Status");
        Runnable refresh = () -> {
            Keluhan.Status selected = status.getSelectedIndex() == 0
                    ? null : Keluhan.Status.valueOf((String) status.getSelectedItem());
            runAsync(() -> {
                List<Keluhan> complaints = context.complaints().list(session, selected);
                List<Kamar> rooms = context.rooms().list(session, null, null, null);
                Map<Integer, String> numbers = rooms.stream()
                        .collect(java.util.stream.Collectors.toMap(Kamar::id, Kamar::nomor));
                return complaints.stream().map(complaint -> new ComplaintRow(
                        complaint, numbers.getOrDefault(complaint.kamarId(), "?"))).toList();
            }, rows -> setRows(table, rows.stream().map(row -> new Object[]{
                    row.complaint().id(), row.roomNumber(), row.complaint().deskripsi(),
                    date(row.complaint().tanggalLapor()), row.complaint().status()
            }).toArray(Object[][]::new)));
        };
        filter.addActionListener(event -> refresh.run());
        report.addActionListener(event -> runAsync(
                () -> context.rooms().list(session, null, null, null),
                rooms -> complaintDialog(rooms, refresh)));
        advance.addActionListener(event -> {
            Integer id = selectedId(table);
            if (id == null) {
                info("Pilih keluhan yang akan ditindaklanjuti.");
                return;
            }
            String statusText = String.valueOf(table.getValueAt(table.getSelectedRow(), 4));
            if ("SELESAI".equals(statusText)) {
                info("Keluhan ini sudah selesai.");
                return;
            }
            Keluhan.Status target = "BARU".equals(statusText)
                    ? Keluhan.Status.DIPROSES : Keluhan.Status.SELESAI;
            runAsync(() -> {
                context.complaints().advanceStatus(session, id, target);
                return null;
            }, ignored -> refresh.run());
        });
        refresh.run();
        addToolbar(page, toolbar(status, filter, report, advance));
        addCenter(page, tablePanel(table));
        return page;
    }

    private void complaintDialog(List<Kamar> rooms, Runnable refresh) {
        if (rooms.isEmpty()) {
            info("Belum ada kamar yang dapat dipilih.");
            return;
        }
        JComboBox<Kamar> room = new JComboBox<>(rooms.toArray(Kamar[]::new));
        room.setRenderer(this.<Kamar>renderer(
                item -> item == null ? "Pilih kamar" : item.nomor() + " · " + item.namaTipe()));
        JTextField date = new JTextField(LocalDate.now().toString(), 18);
        JTextArea description = new JTextArea(5, 24);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        JPanel form = formPanel(
                new String[]{"Kamar", "Tanggal laporan (yyyy-MM-dd)", "Deskripsi"},
                new JComponent[]{room, date, new JScrollPane(description)});
        if (confirmForm("Catat keluhan", form)) {
            try {
                LocalDate reportDate = LocalDate.parse(date.getText().trim());
                Kamar selectedRoom = (Kamar) room.getSelectedItem();
                runAsync(() -> context.complaints().report(
                        session, selectedRoom.id(), description.getText(), reportDate),
                        ignored -> refresh.run());
            } catch (RuntimeException exception) {
                showError("Tanggal atau kamar keluhan tidak valid.", exception);
            }
        }
    }

    private JPanel usersPage() {
        JPanel page = createPage("Pengguna", "ADMIN dapat mengelola akun dan peran akses.");
        JButton create = SwingTheme.button("Tambah pengguna", true);
        JButton role = SwingTheme.button("Ubah peran", false);
        JButton delete = SwingTheme.button("Hapus pengguna", false);
        JTable table = newTable("ID", "Username", "Peran");
        Runnable refresh = () -> runAsync(() -> context.users().list(session),
                rows -> setRows(table, rows.stream().map(user -> new Object[]{
                        user.id(), user.username(), user.role()
                }).toArray(Object[][]::new)));
        create.addActionListener(event -> userDialog(refresh));
        role.addActionListener(event -> {
            Integer id = selectedId(table);
            if (id == null) {
                info("Pilih akun yang akan diubah.");
                return;
            }
            JComboBox<Role> roleChoice = new JComboBox<>(Role.values());
            roleChoice.setSelectedItem(Role.valueOf(String.valueOf(table.getValueAt(table.getSelectedRow(), 2))));
            if (confirmForm("Ubah peran", formPanel(
                    new String[]{"Peran baru"}, new JComponent[]{roleChoice}))) {
                runAsync(() -> {
                    context.users().changeRole(session, id, (Role) roleChoice.getSelectedItem());
                    return null;
                }, ignored -> refresh.run());
            }
        });
        delete.addActionListener(event -> {
            Integer id = selectedId(table);
            if (id == null) {
                info("Pilih akun yang akan dihapus.");
            } else if (confirm("Hapus akun pengguna terpilih?")) {
                runAsync(() -> {
                    context.users().delete(session, id);
                    return null;
                }, ignored -> refresh.run());
            }
        });
        refresh.run();
        addToolbar(page, toolbar(create, role, delete));
        addCenter(page, tablePanel(table));
        return page;
    }

    private void userDialog(Runnable refresh) {
        JTextField username = new JTextField(20);
        JPasswordField password = new JPasswordField(20);
        JComboBox<Role> role = new JComboBox<>(Role.values());
        role.setSelectedItem(Role.PENGELOLA);
        if (confirmForm("Tambah pengguna", formPanel(
                new String[]{"Username", "Kata sandi (min. 12 karakter)", "Peran"},
                new JComponent[]{username, password, role}))) {
            char[] chars = password.getPassword();
            runAsync(() -> {
                try {
                    return context.users().create(
                            session, username.getText(), chars, (Role) role.getSelectedItem());
                } finally {
                    java.util.Arrays.fill(chars, '\0');
                }
            }, ignored -> refresh.run());
            password.setText("");
        }
    }

    private JPanel roomTypesPage() {
        JPanel page = createPage("Tipe kamar", "Kelola kategori kamar dan harga sewa bulanan.");
        JButton create = SwingTheme.button("Tambah tipe", true);
        JButton edit = SwingTheme.button("Ubah tipe", false);
        JButton delete = SwingTheme.button("Hapus tipe", false);
        JTable table = newTable("ID", "Nama tipe", "Harga sewa");
        Runnable refresh = () -> runAsync(() -> context.roomTypes().list(session),
                rows -> setRows(table, rows.stream().map(type -> new Object[]{
                        type.id(), type.nama(), rupiah(type.hargaSewa())
                }).toArray(Object[][]::new)));
        create.addActionListener(event -> roomTypeDialog(null, refresh));
        edit.addActionListener(event -> {
            TipeKamar selected = selectedType(table);
            if (selected == null) {
                info("Pilih tipe kamar yang akan diubah.");
            } else {
                roomTypeDialog(selected, refresh);
            }
        });
        delete.addActionListener(event -> {
            Integer id = selectedId(table);
            if (id == null) {
                info("Pilih tipe kamar yang akan dihapus.");
            } else if (confirm("Hapus tipe kamar terpilih?")) {
                runAsync(() -> {
                    context.roomTypes().delete(session, id);
                    return null;
                }, ignored -> refresh.run());
            }
        });
        refresh.run();
        addToolbar(page, toolbar(create, edit, delete));
        addCenter(page, tablePanel(table));
        return page;
    }

    private void roomTypeDialog(TipeKamar selected, Runnable refresh) {
        JTextField name = new JTextField(selected == null ? "" : selected.nama(), 22);
        JTextField rent = new JTextField(selected == null ? "" : selected.hargaSewa().toPlainString(), 22);
        if (confirmForm(selected == null ? "Tambah tipe kamar" : "Ubah tipe kamar",
                formPanel(new String[]{"Nama tipe", "Harga sewa bulanan"}, new JComponent[]{name, rent}))) {
            try {
                BigDecimal amount = decimal(rent.getText());
                runAsync(() -> {
                    if (selected == null) {
                        return context.roomTypes().create(session, name.getText(), amount);
                    }
                    context.roomTypes().update(session,
                            new TipeKamar(selected.id(), name.getText(), amount));
                    return selected.id();
                }, ignored -> refresh.run());
            } catch (RuntimeException exception) {
                showError("Harga sewa tidak valid.", exception);
            }
        }
    }

    private void exportCsv(String periodText) {
        YearMonth month;
        try {
            month = YearMonth.parse(periodText.trim());
        } catch (RuntimeException exception) {
            showError("Periode ekspor harus berformat yyyy-MM.", exception);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan laporan tagihan CSV");
        chooser.setSelectedFile(new java.io.File("tagihan-" + month + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path target = chooser.getSelectedFile().toPath();
        runAsync(() -> {
            List<BillSummary> rows = context.bills().list(session, month, null);
            StringBuilder csv = new StringBuilder(
                    "id_tagihan,id_sewa,nama_penghuni,nomor_kamar,periode,jatuh_tempo,status,total_tagihan,total_bayar,sisa\r\n");
            rows.forEach(bill -> csv.append(bill.billId()).append(',')
                    .append(bill.leaseId()).append(',')
                    .append(csvEscape(bill.occupantName())).append(',')
                    .append(csvEscape(bill.roomNumber())).append(',')
                    .append(bill.period()).append(',')
                    .append(bill.dueDate()).append(',')
                    .append(bill.status()).append(',')
                    .append(bill.total().toPlainString()).append(',')
                    .append(bill.paid().toPlainString()).append(',')
                    .append(bill.remaining().toPlainString()).append("\r\n"));
            try {
                Files.writeString(target, csv.toString(), StandardCharsets.UTF_8);
            } catch (IOException exception) {
                throw new IllegalStateException("File laporan tidak dapat disimpan.", exception);
            }
            return rows.size();
        }, count -> info("Laporan " + month + " berhasil diekspor (" + count + " baris)."));
    }

    private void reportPreview(String title, String text) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setLayout(new BorderLayout(10, 10));
        JTextArea preview = new JTextArea(text, 24, 76);
        preview.setEditable(false);
        preview.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        preview.setBackground(SwingTheme.PAPER);
        preview.setBorder(new EmptyBorder(14, 14, 14, 14));
        dialog.add(new JScrollPane(preview), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton print = SwingTheme.button("Cetak", true);
        JButton close = SwingTheme.button("Tutup", false);
        print.addActionListener(event -> printText(preview));
        close.addActionListener(event -> dialog.dispose());
        actions.add(print);
        actions.add(close);
        dialog.add(actions, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void printText(JTextArea text) {
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return text.print(null, null, true, null, null, true);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        info("Dokumen berhasil dikirim ke antrean cetak.");
                    }
                } catch (Exception exception) {
                    showError("Dokumen tidak dapat dicetak.", exception.getCause() == null
                            ? exception : exception.getCause());
                }
            }
        };
        worker.execute();
    }

    private String billReportText(YearMonth month, List<BillSummary> bills) {
        StringBuilder text = new StringBuilder("CLOUD KOS — LAPORAN TAGIHAN\n")
                .append("Periode: ").append(month).append("\n")
                .append("Dicetak: ").append(date(LocalDate.now())).append("\n\n");
        text.append(String.format("%-7s %-16s %-9s %-10s %-16s %-16s%n",
                "ID", "PENGHUNI", "KAMAR", "STATUS", "TOTAL", "SISA"));
        text.append("-".repeat(82)).append('\n');
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal remaining = BigDecimal.ZERO;
        for (BillSummary bill : bills) {
            text.append(String.format("%-7d %-16s %-9s %-10s %-16s %-16s%n",
                    bill.billId(),
                    truncate(bill.occupantName(), 16),
                    truncate(bill.roomNumber(), 9),
                    bill.status(),
                    rupiah(bill.total()),
                    rupiah(bill.remaining())));
            total = total.add(bill.total());
            remaining = remaining.add(bill.remaining());
        }
        text.append("-".repeat(82)).append('\n');
        text.append("Jumlah tagihan: ").append(bills.size()).append('\n');
        text.append("Total tagihan: ").append(rupiah(total)).append('\n');
        text.append("Total sisa: ").append(rupiah(remaining)).append('\n');
        return text.toString();
    }

    private JTable billTable() {
        return newTable("ID tagihan", "ID sewa", "Penghuni", "Kamar", "Periode",
                "Jatuh tempo", "Status", "Total", "Terbayar", "Sisa");
    }

    private void setBillRows(JTable table, List<BillSummary> rows) {
        setRows(table, rows.stream().map(bill -> new Object[]{
                bill.billId(), bill.leaseId(), bill.occupantName(), bill.roomNumber(),
                bill.period(), date(bill.dueDate()), bill.status(),
                rupiah(bill.total()), rupiah(bill.paid()), rupiah(bill.remaining())
        }).toArray(Object[][]::new));
    }

    private BillSummary selectedBill(JTable table) {
        Integer id = selectedId(table);
        if (id == null) {
            return null;
        }
        int selected = table.getSelectedRow();
        return new BillSummary(
                id,
                ((Number) table.getValueAt(selected, 1)).intValue(),
                YearMonth.parse(String.valueOf(table.getValueAt(selected, 4))),
                LocalDate.now(),
                String.valueOf(table.getValueAt(selected, 6)),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                parseRupiah(table.getValueAt(selected, 9)),
                String.valueOf(table.getValueAt(selected, 2)),
                String.valueOf(table.getValueAt(selected, 3)));
    }

    private Penghuni selectedOccupant(JTable table) {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            return null;
        }
        return new Penghuni(
                ((Number) table.getValueAt(selected, 0)).intValue(),
                String.valueOf(table.getValueAt(selected, 1)),
                String.valueOf(table.getValueAt(selected, 2)),
                String.valueOf(table.getValueAt(selected, 3)));
    }

    private TipeKamar selectedType(JTable table) {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            return null;
        }
        BigDecimal rent = parseRupiah(table.getValueAt(selected, 2));
        return new TipeKamar(
                ((Number) table.getValueAt(selected, 0)).intValue(),
                String.valueOf(table.getValueAt(selected, 1)),
                rent);
    }

    private Integer selectedId(JTable table) {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            return null;
        }
        return ((Number) table.getValueAt(selected, 0)).intValue();
    }

    private JPanel createPage(String title, String subtitle) {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(SwingTheme.IVORY);
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(27, 31, 28, 31));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(SwingTheme.TITLE);
        titleLabel.setForeground(SwingTheme.TEXT);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setForeground(SwingTheme.MUTED);
        heading.add(titleLabel);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitleLabel);
        body.add(heading, BorderLayout.NORTH);
        page.putClientProperty("body", body);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel pageBody(JPanel page) {
        return (JPanel) page.getClientProperty("body");
    }

    private void addToolbar(JPanel page, JComponent controls) {
        page.putClientProperty("toolbar", controls);
    }

    private void addCenter(JPanel page, JComponent content) {
        JPanel body = pageBody(page);
        JPanel vertical = new JPanel(new BorderLayout(0, 10));
        vertical.setOpaque(false);
        JComponent controls = (JComponent) page.getClientProperty("toolbar");
        if (controls != null) {
            vertical.add(controls, BorderLayout.NORTH);
        }
        vertical.add(content, BorderLayout.CENTER);
        body.add(vertical, BorderLayout.CENTER);
    }

    private JPanel metricCard(String title, String note, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(color);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(231, 232, 224)),
                new EmptyBorder(18, 17, 18, 17)));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(SwingTheme.MUTED);
        JLabel value = new JLabel("—");
        value.setFont(new Font("Segoe UI", Font.BOLD, 26));
        value.setForeground(SwingTheme.TEXT);
        JLabel noteLabel = new JLabel(note);
        noteLabel.setForeground(SwingTheme.MUTED);
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(value);
        card.add(Box.createVerticalStrut(4));
        card.add(noteLabel);
        card.putClientProperty("valueLabel", value);
        card.putClientProperty("noteLabel", noteLabel);
        return card;
    }

    private JPanel toolbar(JComponent... controls) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 8));
        row.setBackground(SwingTheme.IVORY);
        for (JComponent control : controls) {
            if (control instanceof JTextField field) {
                styleInput(field);
                field.setPreferredSize(new Dimension(Math.max(100, field.getPreferredSize().width), 38));
            }
            row.add(control);
        }
        return row;
    }

    private JPanel tablePanel(JTable table) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(SwingTheme.PAPER);
        panel.setBorder(BorderFactory.createLineBorder(SwingTheme.BORDER));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JTable newTable(String... headings) {
        DefaultTableModel model = new DefaultTableModel(headings, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setGridColor(SwingTheme.BORDER);
        table.setBackground(SwingTheme.PAPER);
        table.setSelectionBackground(new Color(230, 238, 230));
        table.setSelectionForeground(SwingTheme.TEXT);
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(242, 244, 238));
        header.setForeground(new Color(94, 107, 96));
        header.setPreferredSize(new Dimension(1, 38));
        return table;
    }

    private void setRows(JTable table, Object[][] rows) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        for (Object[] row : rows) {
            model.addRow(row);
        }
    }

    private JPanel formPanel(String[] labels, JComponent[] controls) {
        JPanel form = new JPanel(new GridLayout(labels.length, 2, 12, 11));
        form.setBackground(SwingTheme.PAPER);
        form.setBorder(new EmptyBorder(12, 14, 12, 14));
        for (int i = 0; i < labels.length; i++) {
            JLabel label = fieldLabel(labels[i]);
            label.setForeground(SwingTheme.TEXT);
            form.add(label);
            JComponent control = controls[i];
            if (control instanceof JTextField field) {
                styleInput(field);
            }
            form.add(control);
        }
        return form;
    }

    private boolean confirmForm(String title, JComponent form) {
        return JOptionPane.showConfirmDialog(
                this, form, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(
                this, message, "Konfirmasi", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
                == JOptionPane.YES_OPTION;
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(this, message, "Cloud Kos", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message, Throwable failure) {
        Throwable cause = failure;
        while (cause.getCause() != null
                && !(cause instanceof DomainException)
                && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        String detail = cause.getMessage() == null ? message : cause.getMessage();
        JOptionPane.showMessageDialog(this, detail, message, JOptionPane.ERROR_MESSAGE);
    }

    private <T> void runAsync(Supplier<T> action, Consumer<T> success) {
        runAsync(action, success, failure -> showError("Permintaan tidak berhasil diproses.", failure));
    }

    private <T> void runAsync(Supplier<T> action, Consumer<T> success, Consumer<Throwable> failureHandler) {
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        if (activityLabel != null) {
            activityLabel.setText("Memproses...");
        }
        SwingWorker<T, Void> worker = new SwingWorker<>() {
            @Override
            protected T doInBackground() {
                return action.get();
            }

            @Override
            protected void done() {
                setCursor(java.awt.Cursor.getDefaultCursor());
                if (activityLabel != null) {
                    activityLabel.setText("Siap");
                }
                try {
                    success.accept(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    failureHandler.accept(exception);
                } catch (java.util.concurrent.ExecutionException exception) {
                    failureHandler.accept(exception.getCause() == null ? exception : exception.getCause());
                } catch (java.util.concurrent.CancellationException exception) {
                    failureHandler.accept(exception);
                }
            }
        };
        worker.execute();
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SwingTheme.BODY_BOLD);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void styleInput(JComponent field) {
        field.setFont(SwingTheme.BODY);
        field.setBackground(SwingTheme.PAPER);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SwingTheme.BORDER),
                new EmptyBorder(8, 10, 8, 10)));
    }

    private JLabel readOnlyLabel(String text) {
        JLabel label = new JLabel(text);
        label.setBorder(new EmptyBorder(8, 4, 8, 4));
        return label;
    }

    private <T> DefaultListCellRenderer renderer(java.util.function.Function<T, String> text) {
        return new DefaultListCellRenderer() {
            @Override
            @SuppressWarnings("unchecked")
            public Component getListCellRendererComponent(
                    javax.swing.JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(text.apply((T) value));
                return this;
            }
        };
    }

    private void showCard(String name) {
        ((CardLayout) root.getLayout()).show(root, name);
        root.revalidate();
        root.repaint();
    }

    private static BigDecimal decimal(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Nilai angka wajib diisi.");
        }
        return new BigDecimal(value.trim().replace(",", "."));
    }

    private static BigDecimal parseRupiah(Object value) {
        String text = String.valueOf(value).replaceAll("[^0-9,.-]", "").replace(".", "").replace(",", ".");
        if (text.isBlank()) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(text);
    }

    private static String rupiah(BigDecimal value) {
        return java.text.NumberFormat.getCurrencyInstance(INDONESIAN).format(value);
    }

    private static String date(LocalDate value) {
        return DATE_FORMAT.format(value);
    }

    private static String csvEscape(String value) {
        return "\"" + (value == null ? "" : value.replace("\"", "\"\"")) + "\"";
    }

    private static String truncate(String value, int maxLength) {
        if (value == null) {
            return "-";
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength - 1) + "…";
    }

    private static String html(String value) {
        if (value == null) {
            return "Username atau kata sandi tidak sesuai.";
        }
        return "<html>" + value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;") + "</html>";
    }

    private static void setRows(JTable table, List<Object[]> rows) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        rows.forEach(model::addRow);
    }

    private record LeaseOptions(List<Penghuni> occupants, List<Kamar> rooms) {
    }

    private record ComplaintRow(Keluhan complaint, String roomNumber) {
    }
}

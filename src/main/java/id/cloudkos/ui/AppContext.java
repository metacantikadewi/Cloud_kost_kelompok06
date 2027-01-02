package id.cloudkos.ui;

import id.cloudkos.security.AuthService;
import id.cloudkos.repository.PenggunaRepository;
import id.cloudkos.repository.DashboardRepository;
import id.cloudkos.repository.KamarRepository;
import id.cloudkos.repository.KeluhanRepository;
import id.cloudkos.repository.PembayaranRepository;
import id.cloudkos.repository.PenghuniRepository;
import id.cloudkos.repository.SewaRepository;
import id.cloudkos.repository.TagihanRepository;
import id.cloudkos.repository.TipeKamarRepository;
import id.cloudkos.service.DashboardService;
import id.cloudkos.service.KamarService;
import id.cloudkos.service.KeluhanService;
import id.cloudkos.service.ManajemenPenggunaService;
import id.cloudkos.service.PembayaranService;
import id.cloudkos.service.PenghuniService;
import id.cloudkos.service.SewaService;
import id.cloudkos.service.TagihanService;
import id.cloudkos.service.TipeKamarService;
import javax.sql.DataSource;

/** Kumpulan layanan aplikasi yang dibagikan oleh antarmuka Swing. */
public final class AppContext {
    private final AuthService auth;
    private final DashboardService dashboard;
    private final KamarService rooms;
    private final PenghuniService occupants;
    private final SewaService leases;
    private final TagihanService bills;
    private final PembayaranService payments;
    private final KeluhanService complaints;
    private final ManajemenPenggunaService users;
    private final TipeKamarService roomTypes;

    public AppContext(DataSource dataSource) {
        PenggunaRepository penggunaDao = new PenggunaRepository(dataSource);
        KamarRepository kamarDao = new KamarRepository(dataSource);
        PenghuniRepository penghuniDao = new PenghuniRepository(dataSource);
        SewaRepository sewaDao = new SewaRepository(dataSource);
        TagihanRepository tagihanDao = new TagihanRepository(dataSource);
        auth = new AuthService(penggunaDao);
        dashboard = new DashboardService(new DashboardRepository(dataSource));
        rooms = new KamarService(dataSource, kamarDao, sewaDao);
        occupants = new PenghuniService(dataSource, penghuniDao);
        leases = new SewaService(dataSource, penghuniDao, kamarDao, sewaDao);
        bills = new TagihanService(dataSource, tagihanDao);
        payments = new PembayaranService(dataSource, new PembayaranRepository(dataSource));
        complaints = new KeluhanService(dataSource, new KeluhanRepository(dataSource), kamarDao);
        users = new ManajemenPenggunaService(dataSource, penggunaDao);
        roomTypes = new TipeKamarService(dataSource, new TipeKamarRepository(dataSource));
    }

    public AuthService auth() { return auth; }
    public DashboardService dashboard() { return dashboard; }
    public KamarService rooms() { return rooms; }
    public PenghuniService occupants() { return occupants; }
    public SewaService leases() { return leases; }
    public TagihanService bills() { return bills; }
    public PembayaranService payments() { return payments; }
    public KeluhanService complaints() { return complaints; }
    public ManajemenPenggunaService users() { return users; }
    public TipeKamarService roomTypes() { return roomTypes; }
}

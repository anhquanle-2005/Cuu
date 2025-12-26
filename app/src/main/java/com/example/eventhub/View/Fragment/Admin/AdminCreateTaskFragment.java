package com.example.eventhub.View.Fragment.Admin;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.example.eventhub.Model.SessionManager;
import com.example.eventhub.Model.SuKien;
import com.example.eventhub.R;
import com.example.eventhub.ViewModel.SuKienViewModel;
import com.example.eventhub.ViewModel.TaiKhoanViewModel;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;


public class AdminCreateTaskFragment extends Fragment {

    private EditText edtTenSK, edtMoTa, edtDiaDiem, edtDiaChi;
    private EditText edtNgayBatDau, edtGioBatDau, edtNgayKetThuc, edtGioKetThuc;
    private EditText edtLoaiSK, edtSoLuong, edtDiemCong, edtCoSo;
    private LinearLayout layoutUploadImage;
    private ImageView btnBack, imgPosterPreview;
    private Button btnCreateTask;
    private SessionManager sessionManager;
    private SuKienViewModel suKienViewModel;

    private boolean isCloudinaryInit = false;
    private Uri selectedImageUri;
    private String anhSauUpLoad;
    private final ActivityResultLauncher<String> mGetContent = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    imgPosterPreview.setImageURI(uri);
                    imgPosterPreview.setImageTintList(null);
                    imgPosterPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
                }
            }
    );

    public AdminCreateTaskFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_create_task, container, false);
        initCloudinary();
        initViews(view);
        setupClickListeners();
        setupUI(view);
        suKienViewModel = new ViewModelProvider(requireActivity()).get(SuKienViewModel.class);
        suKienViewModel.getThongBaoThem().observe(getViewLifecycleOwner(),tb->{
            if(tb!= null)
            {
                Toast.makeText(requireContext(),tb,Toast.LENGTH_LONG).show();
                suKienViewModel.setThongBaoThem(null);
                Navigation.findNavController(requireView()).navigate(R.id.nav_home_admin);
            }
        });



        return view;
    }

    private void upLoadAnh() {
        Toast.makeText(requireContext(), "Đang upload...", Toast.LENGTH_SHORT).show();
        MediaManager.get().upload(selectedImageUri)
                .option("folder","Poster")
                .callback(new UploadCallback() {
                    @Override
                    public void onStart(String requestId) {

                    }

                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {

                    }

                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        if(!isAdded()|| getActivity()== null) return;
                        anhSauUpLoad = (String) resultData.get("secure_url");
                        requireActivity().runOnUiThread(()->{
                            Toast.makeText(requireContext(), "Upload Xong!", Toast.LENGTH_SHORT).show();
                            Calendar calendar = Calendar.getInstance();
                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
// 3. Chuyển thành chuỗi String
                            String ngayHomNay = sdf.format(calendar.getTime());
                            int diem = Integer.parseInt(edtDiemCong.getText().toString().trim());


                            SuKien suKien = new SuKien(edtTenSK.getText().toString().trim(),anhSauUpLoad,"Sắp diễn ra",edtNgayBatDau.getText().toString().trim()+" "+edtGioBatDau.getText().toString().trim(),edtNgayKetThuc.getText().toString().trim()+" "+edtGioKetThuc.getText().toString().trim(),edtCoSo.getText().toString().trim(),
                                    edtDiaDiem.getText().toString().trim(), diem,edtMoTa.getText().toString().trim(),
                                    Integer.parseInt(edtSoLuong.getText().toString().trim()),TaiKhoanViewModel.getTaikhoan().getValue().getMaTk() ,
                                    ngayHomNay,edtLoaiSK.getText().toString().trim(),edtDiaChi.getText().toString().trim());
                            suKienViewModel.themsk(suKien);

                        });
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {

                    }

                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {

                    }
                }).dispatch();

    }
    private void initCloudinary() {
        // Kiểm tra xem đã init chưa để tránh crash app
        try {
            MediaManager.get();
            isCloudinaryInit = true; // Đã init rồi thì thôi
        } catch (IllegalStateException e) {
            // Chưa init thì tiến hành cấu hình
            Map<String, String> config = new HashMap<>();
            config.put("cloud_name", "dtcxoncos");
            config.put("api_key", "377214999613828");
            config.put("api_secret", "nXlq4zx9OmZ5ybPEdNnDH1Z7ZjM");
            // config.put("secure", "true"); // Để trả về link https

            MediaManager.init(requireContext(), config);
            isCloudinaryInit = true;
        }
    }
    private void initViews(View view) {
        btnBack = view.findViewById(R.id.btn_back);
        layoutUploadImage = view.findViewById(R.id.layout_upload_image);
        imgPosterPreview = (ImageView) layoutUploadImage.getChildAt(0);

        edtTenSK = view.findViewById(R.id.edt_ten_su_kien);
        edtMoTa = view.findViewById(R.id.edt_mo_ta);
        edtLoaiSK = view.findViewById(R.id.edt_loai_sk);

        edtSoLuong = view.findViewById(R.id.edt_so_luong);
        edtSoLuong.setInputType(InputType.TYPE_CLASS_NUMBER); // T???i ??u ch??? nh???p s???

        edtDiemCong = view.findViewById(R.id.edt_diem_cong);
        edtDiemCong.setInputType(InputType.TYPE_CLASS_NUMBER); // T???i ??u ch??? nh???p s???

        edtCoSo = view.findViewById(R.id.edt_co_so);
        edtDiaDiem = view.findViewById(R.id.edt_dia_diem);
        edtDiaChi = view.findViewById(R.id.edt_dia_chi);

        edtNgayBatDau = view.findViewById(R.id.tv_ngay_bat_dau);
        edtGioBatDau = view.findViewById(R.id.tv_gio_bat_dau);
        edtNgayKetThuc = view.findViewById(R.id.tv_ngay_ket_thuc);
        edtGioKetThuc = view.findViewById(R.id.tv_gio_ket_thuc);

        btnCreateTask = view.findViewById(R.id.btn_create_task);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> requireActivity().onBackPressed());

        String[] optionsLoai = {"Văn nghệ", "Hội thảo", "Chủ nhật xanh"};
        edtLoaiSK.setOnClickListener(v -> showOptionsDialog("Chọn loại sự kiện", optionsLoai, edtLoaiSK));

        String[] optionsCoSo = {"Cơ sở 1", "Cơ sở 2"};
        edtCoSo.setOnClickListener(v -> showOptionsDialog("Chọn cơ sở", optionsCoSo, edtCoSo));
        // ??p d???ng m???t n??? dd/mm/yyyy cho nh???p tay
        applyDateMask(edtNgayBatDau);
        applyDateMask(edtNgayKetThuc);

        // B???t s??? ki???n click v??o icon l???ch (b??n ph???i EditText) ????? hi???n Picker
        setupCalendarIconTouch(edtNgayBatDau);
        setupCalendarIconTouch(edtNgayKetThuc);

        edtGioBatDau.setOnClickListener(v -> showTimePicker(edtGioBatDau));
        edtGioKetThuc.setOnClickListener(v -> showTimePicker(edtGioKetThuc));

        layoutUploadImage.setOnClickListener(v ->{
            mGetContent.launch("image/*");
        } );
        btnCreateTask.setOnClickListener(v ->{

            if( validateAndCreateEvent())
                upLoadAnh();
        } );
    }

    private void setupCalendarIconTouch(EditText editText) {
        editText.setOnTouchListener((v, event) -> {
            final int DRAWABLE_RIGHT = 2;
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (event.getRawX() >= (editText.getRight() - editText.getCompoundDrawables()[DRAWABLE_RIGHT].getBounds().width())) {
                    showDatePicker(editText);
                    return true;
                }
            }
            return false;
        });
    }

    private void applyDateMask(EditText et) {
        et.addTextChangedListener(new TextWatcher() {
            private String current = "";
            private final Calendar cal = Calendar.getInstance();

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!s.toString().equals(current)) {
                    String clean = s.toString().replaceAll("[^\\d]", "");
                    String cleanC = current.replaceAll("[^\\d]", "");

                    int cl = clean.length();
                    int sel = cl;
                    for (int i = 2; i <= cl && i <= 4; i += 2) sel++;
                    if (clean.equals(cleanC)) sel--;

                    if (clean.length() < 8) {
                        String ddmmyyyy = "DDMMYYYY";
                        clean = clean + ddmmyyyy.substring(clean.length());
                    } else {
                        int day = Integer.parseInt(clean.substring(0, 2));
                        int mon = Integer.parseInt(clean.substring(2, 4));
                        int year = Integer.parseInt(clean.substring(4, 8));

                        mon = mon < 1 ? 1 : Math.min(mon, 12);
                        cal.set(Calendar.MONTH, mon - 1);
                        year = (year < 1900) ? 1900 : Math.min(year, 2100);
                        cal.set(Calendar.YEAR, year);
                        day = Math.min(day, cal.getActualMaximum(Calendar.DATE));
                        clean = String.format(Locale.getDefault(), "%02d%02d%04d", day, mon, year);
                    }

                    clean = String.format("%s/%s/%s", clean.substring(0, 2), clean.substring(2, 4), clean.substring(4, 8));
                    current = clean;
                    et.setText(current);
                    et.setSelection(Math.min(sel, current.length()));
                }
            }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private boolean validateAndCreateEvent() {
        if (selectedImageUri == null) {
            Toast.makeText(getContext(), "Vui lòng chọn hình ảnh sự kiện", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (isFieldEmpty(edtTenSK, "Tên sự kiện")) return false;
        if (isFieldEmpty(edtMoTa, "Mô tả sự kiện")) return false;
        if (isFieldEmpty(edtLoaiSK, "Loại sự kiện")) return false;
        if (isFieldEmpty(edtSoLuong, "Số lượng")) return false;
        if (isFieldEmpty(edtDiemCong, "Điểm cộng")) return false;
        if (isFieldEmpty(edtCoSo, "Cơ sở")) return false;
        if (isFieldEmpty(edtNgayBatDau, "Ngày bắt đầu")) return false;
        if (isFieldEmpty(edtGioBatDau, "Giờ bắt đầu")) return false;
        if (isFieldEmpty(edtNgayKetThuc, "Ngày kết thúc")) return false;
        if (isFieldEmpty(edtGioKetThuc, "Giờ kết thúc")) return false;
        return true;

//        callApiCreateEvent();

    }



    private File getFileFromUri(Uri uri) {
        try {
            File file = new File(requireContext().getCacheDir(), "temp_poster.jpg");
            java.io.InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
            java.io.FileOutputStream outputStream = new java.io.FileOutputStream(file);
            byte[] buffer = new byte[1024];
            int read;
            while ((read = inputStream.read(buffer)) != -1) outputStream.write(buffer, 0, read);
            outputStream.close();
            return file;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }



    private void showOptionsDialog(String title, String[] items, EditText target) {
        new AlertDialog.Builder(requireContext()).setTitle(title).setItems(items, (dialog, which) -> target.setText(items[which])).show();
    }

    private void showDatePicker(EditText editText) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (view, y, m, d) ->
                editText.setText(String.format(Locale.getDefault(), "%02d/%02d/%d", d, m + 1, y)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker(EditText editText) {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(requireContext(), (view, h, min) ->
                editText.setText(String.format(Locale.getDefault(), "%02d:%02d", h, min)),
                c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private boolean isFieldEmpty(EditText editText, String fieldName) {
        if (editText.getText().toString().trim().isEmpty()) {
            editText.setError("Vui lòng nhập/chọn " + fieldName);
            editText.requestFocus();
            return true;
        }
        return false;
    }

    private void setupUI(View view) {
        if (!(view instanceof EditText)) {
            view.setOnTouchListener((v, event) -> {
                hideSoftKeyboard();
                v.clearFocus();
                return false;
            });
        }
        if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) setupUI(((ViewGroup) view).getChildAt(i));
        }
    }

    private void hideSoftKeyboard() {
        View focusView = requireActivity().getCurrentFocus();
        if (focusView != null) {
            InputMethodManager imm = (InputMethodManager) requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(focusView.getWindowToken(), 0);
        }
    }
}



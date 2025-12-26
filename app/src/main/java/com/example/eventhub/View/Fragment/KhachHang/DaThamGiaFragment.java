package com.example.eventhub.View.Fragment.KhachHang;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventhub.Adapter.EventAdapter;
import com.example.eventhub.Model.SuKien;
import com.example.eventhub.Model.ThamGiaSuKien;
import com.example.eventhub.R;
import com.example.eventhub.ViewModel.SuKienViewModel;
import com.example.eventhub.ViewModel.TaiKhoanViewModel;

import java.util.ArrayList;
import java.util.List;

public class DaThamGiaFragment extends Fragment {

    private RecyclerView recyclerView;
    private EventAdapter adapter;
    private List<SuKien> eventList;
    private static final String ARG_USER_ID = "USER_ID";

    private SuKienViewModel suKienViewModel;

    public static DaThamGiaFragment newInstance() {
        DaThamGiaFragment fragment = new DaThamGiaFragment();
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        suKienViewModel = new ViewModelProvider(requireActivity()).get(SuKienViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_event_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recyclerView);
        setupRecyclerView();

        observeViewModel();


        adapter.setListener(new EventAdapter.OnClickItemListener() {
            @Override
            public void onClickItem(SuKien suKien) {
                if(suKien!=null)
                {
                    ThamGiaSuKien thamGiaSuKien = new ThamGiaSuKien(TaiKhoanViewModel.getTaikhoan().getValue().getMaTk(),suKien.getMaSK());
                    suKienViewModel.suKienDaThamGia(thamGiaSuKien);

                    Navigation.findNavController(requireView()).navigate(R.id.trangThaiMinhChungFragment);


                }
            }
        });

    }

    private void observeViewModel() {
        suKienViewModel.getListSKDaThamGia().observe(getViewLifecycleOwner(), sukiens -> {
            if (sukiens != null) {
                eventList.clear();
                eventList.addAll(sukiens);
                adapter.notifyDataSetChanged();
            }
        });

        suKienViewModel.getErr().observe(getViewLifecycleOwner(), errorMsg -> {
            if (errorMsg != null && getContext() != null) {
                Toast.makeText(getContext(), errorMsg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupRecyclerView() {
        eventList = new ArrayList<>();
        adapter = new EventAdapter(eventList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }
    @Override
    public void onResume() {
        super.onResume();
        // Gọi load dữ liệu ở đây để đảm bảo mỗi khi màn hình hiện lên là load lại
        if (TaiKhoanViewModel.getTaikhoan().getValue() != null) {
            suKienViewModel.loadSuKienDaThamGia(TaiKhoanViewModel.getTaikhoan().getValue().getMaTk());
        }
    }
}
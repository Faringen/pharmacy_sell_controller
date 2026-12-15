package com.pharmacy.pharmacy_sell_server.service;

import com.pharmacy.pharmacy_sell_server.exception.BusinessException;
import com.pharmacy.pharmacy_sell_server.model.Category;
import com.pharmacy.pharmacy_sell_server.model.Medicine;
import com.pharmacy.pharmacy_sell_server.repository.BatchRepository;
import com.pharmacy.pharmacy_sell_server.repository.BatchRepository.StockRow;
import com.pharmacy.pharmacy_sell_server.repository.CategoryRepository;
import com.pharmacy.pharmacy_sell_server.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicineService {

    private final MedicineRepository medicineRepo;
    private final CategoryRepository categoryRepo;
    private final BatchRepository batchRepo;

    @Transactional(readOnly = true)
    public List<Medicine> search(String q, Long categoryId, Boolean inStock) {
        String text = (q == null) ? "" : q.trim();
        Map<Long, Long> stock = batchRepo.stockByMedicine().stream()
                .collect(Collectors.toMap(StockRow::getMedicineId, StockRow::getTotal));

        return medicineRepo.searchByText(text).stream()
                .filter(m -> categoryId == null || m.getCategory().getId().equals(categoryId))
                .filter(m -> inStock == null || (stock.getOrDefault(m.getId(), 0L) > 0) == inStock)
                .toList();
    }

    @Transactional(readOnly = true)
    public Medicine get(Long id) {
        return medicineRepo.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Препарат не найден"));
    }

    @Transactional
    public Medicine create(Medicine m) {
        if (medicineRepo.existsByBarcode(m.getBarcode())) {
            throw BusinessException.conflict("Препарат с таким штрихкодом уже есть");
        }
        m.setId(null);
        m.setArchived(false);
        m.setCategory(resolveCategory(m));
        return medicineRepo.save(m);
    }

    @Transactional
    public Medicine update(Long id, Medicine in) {
        Medicine m = get(id);
        if (medicineRepo.existsByBarcodeAndIdNot(in.getBarcode(), id)) {
            throw BusinessException.conflict("Препарат с таким штрихкодом уже есть");
        }
        m.setTradeName(in.getTradeName());
        m.setInnName(in.getInnName());
        m.setCategory(resolveCategory(in));
        m.setDosageForm(in.getDosageForm());
        m.setDosage(in.getDosage());
        m.setManufacturer(in.getManufacturer());
        m.setBarcode(in.getBarcode());
        m.setPrice(in.getPrice());
        m.setPrescription(in.isPrescription());
        m.setMinStock(in.getMinStock());
        return m;
    }

    @Transactional
    public void deleteOrArchive(Long id) {
        Medicine m = get(id);
        if (batchRepo.existsByMedicineId(id)) {
            m.setArchived(true);
        } else {
            medicineRepo.delete(m);
        }
    }

    private Category resolveCategory(Medicine m) {
        if (m.getCategory() == null || m.getCategory().getId() == null) {
            throw BusinessException.badRequest("Не указана категория");
        }
        return categoryRepo.findById(m.getCategory().getId())
                .orElseThrow(() -> BusinessException.notFound("Категория не найдена"));
    }
}
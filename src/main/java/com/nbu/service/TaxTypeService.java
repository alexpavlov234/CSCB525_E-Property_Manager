package com.nbu.service;

import com.nbu.dao.TaxTypeDao;
import com.nbu.dto.request.TaxTypeDto;
import com.nbu.util.ValidatorUtil;

import java.util.List;

public class TaxTypeService {

    public void createTaxType(TaxTypeDto taxTypeDto) {
        validateTaxTypeData(taxTypeDto);
        TaxTypeDao.createTaxType(taxTypeDto);
    }

    public TaxTypeDto getTaxType(long id) {
        return TaxTypeDao.getTaxType(id);
    }

    public List<TaxTypeDto> getAllTaxTypes() {
        return TaxTypeDao.getTaxTypes();
    }

    public void updateTaxType(long id, TaxTypeDto taxTypeDto) {
        taxTypeDto.setId(id);
        validateTaxTypeData(taxTypeDto);
        TaxTypeDao.updateTaxType(taxTypeDto);
    }

    public void deleteTaxType(long id) {
        TaxTypeDao.deleteTaxType(id);
    }

    private void validateTaxTypeData(TaxTypeDto taxTypeDto) {
        ValidatorUtil.validate(taxTypeDto);
    }
}
package com.ocrv.helper.quartz.management.adapter;

import lombok.Builder;

@Builder
public record InternalAdapterProps(
        String adapterId,
        String adapterDesc,
        JobInfoRegist jobInfoRegist
) {
}

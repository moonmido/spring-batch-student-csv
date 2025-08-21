package com.Master_Batch.Master_Batch.Configurations;

import com.Master_Batch.Master_Batch.Models.MyStudent;
import org.springframework.batch.item.ItemProcessor;

public class StudentProcessor implements ItemProcessor<MyStudent,MyStudent> {
    @Override
    public MyStudent process(MyStudent myStudent) throws Exception {
        return myStudent;
    }
}

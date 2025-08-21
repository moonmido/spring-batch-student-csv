package com.Master_Batch.Master_Batch.Configurations;

import com.Master_Batch.Master_Batch.Models.MyStudent;
import com.Master_Batch.Master_Batch.Repositories.StudentRepo;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.data.RepositoryItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfig {

@Autowired
private StudentRepo repo;

private final PlatformTransactionManager platformTransactionManager;
private final JobRepository jobRepository;

    public BatchConfig(PlatformTransactionManager platformTransactionManager, JobRepository jobRepository) {
        this.platformTransactionManager = platformTransactionManager;
        this.jobRepository = jobRepository;
    }

    @Bean
    public FlatFileItemReader<MyStudent> itemReader(){
        FlatFileItemReader<MyStudent> reader = new FlatFileItemReader<>();
        reader.setName("CsvReader");
        reader.setResource(new FileSystemResource("src/main/resources/students.csv"));
        reader.setLinesToSkip(1);
        reader.setLineMapper(lineMapper());
        return reader;
    }

    @Bean
    public LineMapper<MyStudent> lineMapper(){
        DefaultLineMapper<MyStudent> lineMappe = new DefaultLineMapper<>();

        DelimitedLineTokenizer lineTokenizer = new DelimitedLineTokenizer();
        lineTokenizer.setDelimiter(",");
        lineTokenizer.setStrict(false);
        lineTokenizer.setNames("firstname","lastname","age");

        BeanWrapperFieldSetMapper<MyStudent> fieldSetMapper = new BeanWrapperFieldSetMapper<>();
        fieldSetMapper.setTargetType(MyStudent.class);

        lineMappe.setLineTokenizer(lineTokenizer);
        lineMappe.setFieldSetMapper(fieldSetMapper);
        return lineMappe;
    }

    @Bean
    public ItemProcessor<MyStudent,MyStudent> processor(){
        return new StudentProcessor();
    }

    @Bean
    public RepositoryItemWriter<MyStudent> writer(){
        RepositoryItemWriter<MyStudent> repositoryItemWriter = new RepositoryItemWriter<>();
        repositoryItemWriter.setRepository(repo);
        repositoryItemWriter.setMethodName("save");
return repositoryItemWriter;
    }

    @Bean
    public Step step1(){
        return new StepBuilder("csvImport",jobRepository)
                .<MyStudent,MyStudent>chunk(1000,platformTransactionManager)
                .writer(writer())
                .processor(processor())
                .reader(itemReader())
                .taskExecutor(taskExecutor())
                .build();
    }

    @Bean
    public TaskExecutor taskExecutor(){
        SimpleAsyncTaskExecutor simpleAsyncTaskExecutor = new SimpleAsyncTaskExecutor();
        simpleAsyncTaskExecutor.setConcurrencyLimit(10);
        return simpleAsyncTaskExecutor;
    }

    @Bean
    public Job runJob(){
        return new JobBuilder("importStudents",jobRepository)
                .start(step1())
                .build();
    }

}

package com.data.system.utils;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.ThreadMXBean;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class PerformanceUtil {
   public static void recordMemory(){
	   MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
	   MemoryUsage heapMemoryUsage = memoryBean.getHeapMemoryUsage();
	   MemoryUsage nonHeapMemoryUsage = memoryBean.getNonHeapMemoryUsage();
	    log.info("performance: heap={},noHeap={}",heapMemoryUsage,nonHeapMemoryUsage);

   }
   public static void RecordCpuTime(){
	   ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
	   long cpuTime = 0;
	   if (threadBean.isThreadCpuTimeSupported()) {
		   long[] threadIds = threadBean.getAllThreadIds();


		   for (long threadId : threadIds) {
			   cpuTime += threadBean.getThreadCpuTime(threadId);
		   }

		 log.info("performance:CPU Time (in ms): {}",(cpuTime/1000000));
	   } else {
		   log.info("performance: CPU Time measurement is not supported on this platform");
	   }

   }

	public static void main(String[] args) {
		recordMemory();
		RecordCpuTime();
	}
}

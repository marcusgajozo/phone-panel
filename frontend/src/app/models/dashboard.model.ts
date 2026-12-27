export interface BatteryInfo {
  available: boolean;
  charging: boolean;
  capacity: number;
  status: string;
  temperatureC: number;
  voltageV: number;
  currentMa: number;
  health: string;
  technology: string;
}

export interface StorageInfo {
  mountPath: string;
  totalBytes: number;
  usedBytes: number;
  freeBytes: number;
  usedPercent: number;
}

export interface MemoryInfo {
  totalBytes: number;
  availableBytes: number;
  usedBytes: number;
  usedPercent: number;
}

export interface CpuInfo {
  cores: number;
  usagePercent: number;
  perCorePercent: number[];
  load1m: number;
  load5m: number;
  load15m: number;
  historyPercent: number[];
}

export interface SystemInfo {
  deviceName: string;
  hostname: string;
  architecture: string;
  kernel: string;
  cpuCores: number;
  load1m: number;
  load5m: number;
  load15m: number;
  uptimeSeconds: number;
  memory: MemoryInfo;
  cpu: CpuInfo;
  timestampEpochMs: number;
}

export interface ContainerPort {
  ip: string;
  privatePort: number;
  publicPort: number | null;
  type: string;
}

export interface ContainerInfo {
  id: string;
  name: string;
  image: string;
  state: string;
  status: string;
  ports: ContainerPort[];
}

export interface DockerInfo {
  available: boolean;
  version: string | null;
  architecture: string | null;
  runningCount: number;
  totalCount: number;
  containers: ContainerInfo[];
  error: string | null;
}

export interface DashboardResponse {
  system: SystemInfo;
  battery: BatteryInfo;
  storage: StorageInfo;
  docker: DockerInfo;
}

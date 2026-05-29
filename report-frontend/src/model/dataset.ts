export type Dataset = {
  id: string;
  name: string;
};

export type DatasetField = {
  name: string;
  dataType: string;
  numeric: boolean;
  dateLike: boolean;
};

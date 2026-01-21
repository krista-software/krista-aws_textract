# Supported Requests

The AWS Textract extension is used to obtain key-value pairs or tables from documents (image, pdf or text files). 
This extension may return empty values if AWS is unable to extract any fields from the document. This applies for all the catalog requests.
The AWS Textract OCR Extension supports the following catalog requests:

### Process File 
* **Description**: Uploads a file to the conversation which invokes the model.
* **Input Parameters**: Input File.

| Parameter Name | Parameter Type | Required | Supported Formats |
|:--------------:|:--------------:|:--------:|:-----------------:|
|   Input File   |      File      |   Yes    |  PNG, JPG, JPEG   |

* **Output Parameters**: Extracted Key-Value Pairs and Tables from the document.

| Parameter Name  | Parameter Type  | 
|:---------------:|:---------------:|
|   OCR Output    | Unknown Entity  |  

* The output for this request can be blank/empty if Textract is not able to extract anything out of the image.

### Process Files
* **Description**: Request to process large file like PDF. Returns a list of Job Ids which can be used with the 'Get Result By Job Id' catalog request to get the processed result.
Please note that the result can only be obtained by 'Get Result By Job Id' catalog request and no other request.
* **Input Parameters**: File

| Parameter Name | Parameter Type | Required |   Supported formats    |
|:--------------:|:--------------:|:--------:|:----------------------:|
|      File      |      File      |   Yes    | PDF, PNG, JPG and JPEG |

* **Output Parameters**: Job Ids.

| Parameter Name | Parameter Type |
|:--------------:|:--------------:|
|    Job Ids     |  List of Text  |


### Get Result By Job Id
* **Description**: Returns the results associated to a job ID which is obtained after submitting the file in "Process Files" catalog request.
This catalog request will return an error of "Invalid job ID" if an incorrect job id or a job id which is obtained from any other request apart from "Process Files" is submitted here. 
* **Input Parameters**: File

| Parameter Name | Parameter Type | Required  |
|:--------------:|:--------------:|:---------:|
|     Job Id     |      Text      |    Yes    |

* **Output Parameters**: Extract Key-Value Pairs from the ID document.

| Parameter Name | Parameter Type  |
|:--------------:|:---------------:|
|   OCR Output   | Unknown Entity  |

### Process Files For Text
* **Description**: Request to process large text files. Returns Job Id which can be used with the "Get Text File By Job Id" catalog request to get the processed result which would be a text file.
  This catalog request can be used for PDF/image files which have a lot of text which can be extracted in a text file. Please note that the result can only be obtained by "Get Text File By Job Id" catalog request and no other request.
* **Input Parameters**: File

| Parameter Name  | Parameter Type  | Required  |    Supported formats    |
|:---------------:|:---------------:|:---------:|:-----------------------:|
|      File       |      File       |    Yes    | PDF, PNG, JPG and JPEG  |
* **Output Parameters**: Job Id

|  Parameter Name | Parameter Type  |
|:---------------:|:---------------:|
|     Job Id      |      Text       |


### Get Text File By Job Id
* **Description**: Returns the results associated to a job ID which is obtained after submitting the file in "Process Files For Text" catalog request.
  This catalog request will return an error of "Invalid job ID" if an incorrect job id or a job id which is obtained from any other request apart from "Process Files For Text" is submitted here.
* **Input Parameters**: File.

| Parameter Name | Parameter Type | Required  |
|:--------------:|:--------------:|:---------:|
|     Job Id     |      Text      |    Yes    |

* **Output Parameters**: Extract Key-Value Pairs from the ID document.

|  Parameter Name  | Parameter Type |
|:----------------:|:--------------:|
| Output Text File |      File      |

### Process file for location
* **Description**: Returns the result similar to the "Process Files" request but along with the result it also returns the locations of the bounding boxes which contain the key-value pairs in the document.
* **Input Parameters**: Input File

| Parameter Name | Parameter Type | Required | Supported Formats |
|:--------------:|:--------------:|:--------:|:-----------------:|
|   Input File   |      File      |   Yes    |  PNG, JPG, JPEG   |

* **Output Parameters**: Extracted Key-Value Pairs and Tables from the document.

| Parameter Name | Parameter Type  |
|:--------------:|:---------------:|
|   OCR Output   | Unknown Entity  |

* The output for this request can be blank/empty if Textract is not able to extract anything out of the image.

### Process large file with location
* **Description**: Request to process large file like PDF along with the location of the bounding box. Returns a job ID which can be used with the 'Get result by Job Id with location' catalog request to get the processed result.
  Please note that the result can only be obtained by 'Get result by Job Id with location' catalog request and no other request.
* **Input Parameters**: File.

| Parameter Name | Parameter Type | Required |   Supported formats    |
|:--------------:|:--------------:|:--------:|:----------------------:|
|      File      |      File      |   Yes    | PDF, PNG, JPG and JPEG |

* **Output Parameters**: Job Id.

| Parameter Name | Parameter Type |
|:--------------:|:--------------:|
|     Job Id     |      Text      |


### Get result by Job Id with location
* **Description**: Returns the results associated to a job ID which is obtained after submitting the file in "Process large file with location" catalog request.
* **Input Parameters**: File.

| Parameter Name | Parameter Type | Required  |
|:--------------:|:--------------:|:---------:|
|     Job Id     |      Text      |    Yes    |

* **Output Parameters**: Extract Key-Value Pairs from the ID document.

| Parameter Name | Parameter Type  |
|:--------------:|:---------------:|
|   OCR Output   | Unknown Entity  |




var table;
var editMode = false;
var editCategoryId = null;

$(document).ready(function () {
  $('#exportExcel').on('click', function() {
      var searchVal = $('.dataTables_filter input').val();

      $.ajax({
          url: '/category/export/excel',
          method: 'GET',
          data: { search: searchVal },
          xhrFields: {
              responseType: 'blob'
          },
          success: function(data) {
              var blob = new Blob([data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
              var link = document.createElement('a');
              link.href = URL.createObjectURL(blob);
              link.download = 'category.xlsx';
              document.body.appendChild(link);
              link.click();
              document.body.removeChild(link);
              URL.revokeObjectURL(link.href);
          },
          error: function(xhr) {
              console.log('Error while exporting:', xhr);
          }
      });
  });


  loadCategoryList();

  $('.add-btn').click(function () {
    resetForm();
    $('.addmodal').modal('show');
    $('#active').closest('.form-check').hide();
  });

  $('#category_name').on('keypress input', function (e) {
    var regex = /^[a-zA-Z0-9 ]*$/;
    var char = String.fromCharCode(!e.charCode ? e.which : e.charCode);
    if (!regex.test(char)) {
      e.preventDefault();
      return false;
    }
    if ($(this).val().length >= 30 && e.type === 'keypress') {
      e.preventDefault();
      return false;
    }
    if ($(this).val().length > 30) {
      $(this).val($(this).val().substring(0, 30));
    }
  });

  $('#category_description').on('keypress input', function (e) {
    var regex = /^[a-zA-Z0-9 ]*$/;
    var char = String.fromCharCode(!e.charCode ? e.which : e.charCode);
    if (!regex.test(char)) {
      e.preventDefault();
      return false;
    }
    if ($(this).val().length >= 255 && e.type === 'keypress') {
      e.preventDefault();
      return false;
    }
    if ($(this).val().length > 255) {
      $(this).val($(this).val().substring(0, 255));
    }
  });
});

function loadCategoryList() {
  $.ajax({
    url: "/category/list",
    type: "GET",
    success: function (categories) {
      if ($.fn.DataTable.isDataTable('#category_table')) {
        $('#category_table').DataTable().destroy();
      }

      $('#category_table tbody').empty();

      categories.forEach(function (cat) {
        var badge = cat.categoryActive
          ? '<span class="badge badge-success">Yes</span>'
          : '<span class="badge badge-danger">No</span>';

        var rowHtml = `
          <tr>
            <td>
              <a href="javascript:void(0);" onclick="editCategory(${cat.categoryId})" data-toggle="modal" data-target=".addmodal">
                <i class="fas fa-edit text-success"></i>
              </a>
              &nbsp;
              <a class="delete_alert" onclick="deleteCategory(${cat.categoryId})">
                <i class="far fa-trash-alt text-danger"></i>
              </a>
            </td>
            <td>${badge}</td>
            <td>${cat.categoryId}</td>
            <td>${cat.categoryName}</td>
            <td>${cat.categoryDescription}</td>
          </tr>
        `;

        $('#category_table tbody').append(rowHtml);
      });

      table = $('#category_table').DataTable({
        scrollX: true,
        paging: true,
        autoWidth: false,
        pageLength: 15,
        columnDefs: [
          { targets: 0, orderable: false }
        ],
        order: [[2, 'asc']],
        language: {
          paginate: {
            next: '<i class="fa fa-angle-double-right">',
            previous: '<i class="fa fa-angle-double-left">'
          }
        },
        dom:
          "<'row pl-0 pr-1'<'col-xl-9 col-lg-8 col-sm-8'pi><'col-xl-3 col-lg-4 col-sm-4'f>>" +
          "<'row pl-1 pr-1'<'col-xl-12 col-lg-12 col-sm-12'tr>>B",

		buttons: [
		    {
		      extend: 'excelHtml5',
		      title: 'Category_Master_Export',
		      className: 'd-none',
		      exportOptions: {
		        columns: [1, 2, 3, 4],
		        modifier: {
		          search: 'applied' // 🟢 Filtered data only
		        }
		      }
		    }
		  ]
      });
    },
    error: function () {
      warningTostar("Error loading category data.");
    }
  });
}

function editCategory(id) {
  resetForm();
  $.ajax({
    url: "/category/" + id,
    type: "GET",
    success: function (cat) {
      $('#category_name').val(cat.categoryName);
      $('#category_description').val(cat.categoryDescription);
      $('#active').prop('checked', cat.categoryActive).closest('.form-check').show();

      editMode = true;
      editCategoryId = cat.categoryId;
      $('.addmodal').modal('show');
    },
    error: function () {
      warningTostar("Failed to fetch category details.");
    }
  });
}

$('#toastr-success').click(function () {
  var name = $('#category_name').val().trim(),
      desc = $('#category_description').val().trim();

  if (!name || !desc) {
    warningTostar("Please fill all required fields.");
    return false;
  }
  
  if (!name) {
    warningTostar("Please enter Category Name.");
    return false;
  }
  
  if (!desc) {
     warningTostar("Please enter Description.");
     return false;
  }

  if (name.length < 2) {
    warningTostar("Category Name must be at least 2 characters long.");
    return false;
  }

  var isDuplicate = false;
  $('#category_table tbody tr').each(function () {
    var existingName = $(this).find('td').eq(3).text().trim();
    var existingId = $(this).find('td').eq(2).text().trim();
    if (existingName.toLowerCase() === name.toLowerCase()) {
      if (!editMode || existingId != editCategoryId) {
        isDuplicate = true;
        return false;
      }
    }
  });

  if (isDuplicate) {
    warningTostar("Category Name already exists");
    $('#category_name').val('');
    return false;
  }

  var payload = {
    categoryName: name,
    categoryDescription: desc,
    categoryActive: editMode ? $('#active').is(':checked') : true,
    createdby: 1,
    modifiedby: 1
  };

  if (editMode) {
    payload.categoryId = editCategoryId;
  }

  $.ajax({
    url: "/category/save",
    type: "POST",
    contentType: "application/json",
    data: JSON.stringify(payload),
    success: function () {
      successToaster(editMode
        ? "Category updated successfully!"
        : "Category saved successfully!");
      $('.addmodal').modal('hide');
      resetForm();
      loadCategoryList();
    },
    error: function () {
      warningTostar("Error occurred while saving.");
    }
  });
});

function deleteCategory(id) {
	if (!confirm("Are you sure you want to delete this category?")) {
	   return;
	 }
  $.ajax({
    url: "/category/delete/" + id,
    type: "DELETE",
    success: function () {
      successToaster("Deleted Successfully!");
      loadCategoryList();
    },
    error: function () {
      warningTostar("Error while deleting.");
    }
  });
}

function resetForm() {
  $('#category_name').val('');
  $('#category_description').val('');
  $('#active').prop('checked', true).closest('.form-check').hide();
  editMode = false;
  editCategoryId = null;
}

$("#close, #cross").click(function () {
  resetForm();
});

function successToaster(msg) {
  $.toast({
    heading: 'Well done!',
    text: msg,
    position: 'top-right',
    loaderBg: '#5ba035',
    icon: 'success',
    hideAfter: 3000,
    stack: 1
  });
}

function warningTostar(msg) {
  $.toast({
    heading: 'Warning',
    text: msg,
    position: 'top-right',
    icon: 'warning',
    loaderBg: '#e5a111',
    stack: 1
  });
}
